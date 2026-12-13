package com.projet.textile.support;

import com.projet.textile.entity.AppUser;
import com.projet.textile.entity.Client;
import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.Product;
import com.projet.textile.entity.Role;
import com.projet.textile.repository.AppUserRepository;
import com.projet.textile.repository.ClientRepository;
import com.projet.textile.repository.OrderRepository;
import com.projet.textile.repository.ProductRepository;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Depots en memoire pour les tests unitaires de la couche service : aucun serveur de base de donnees,
 * aucun contexte Spring. Seules les methodes utilisees par les services sont simulees ; toute autre
 * methode leve une exception explicite (pour ne pas masquer un appel inattendu).
 */
public final class FakeRepositories {

    private FakeRepositories() {
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    private static void assignId(Object entity, long id) {
        try {
            entity.getClass().getMethod("setId", Long.class).invoke(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object getId(Object entity) {
        try {
            return entity.getClass().getMethod("getId").invoke(entity);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Gestion commune de findById / save / findAll() / count / delete. */
    private static <E> Object common(Map<Long, E> store, AtomicLong ids, Method m, Object[] args) {
        switch (m.getName()) {
            case "findById":
                return Optional.ofNullable(store.get((Long) args[0]));
            case "save": {
                E entity = (E) args[0];
                if (getId(entity) == null) {
                    assignId(entity, ids.incrementAndGet());
                }
                store.put((Long) getId(entity), entity);
                return entity;
            }
            case "findAll":
                if (args == null || args.length == 0) return new ArrayList<>(store.values());
                break;
            case "count":
                return (long) store.size();
            case "delete":
                store.remove((Long) getId(args[0]));
                return null;
            case "toString":
                return "FakeRepository";
            case "hashCode":
                return System.identityHashCode(store);
            case "equals":
                return args[0] == store;
            default:
                break;
        }
        throw new UnsupportedOperationException("Methode non simulee : " + m.getName());
    }

    public static ClientRepository clients(Client... initial) {
        Map<Long, Client> store = new LinkedHashMap<>();
        AtomicLong ids = new AtomicLong();
        for (Client c : initial) {
            if (c.getId() == null) assignId(c, ids.incrementAndGet());
            store.put(c.getId(), c);
        }
        return proxy(ClientRepository.class, (p, m, a) -> common(store, ids, m, a));
    }

    public static ProductRepository products(Product... initial) {
        Map<Long, Product> store = new LinkedHashMap<>();
        AtomicLong ids = new AtomicLong();
        for (Product x : initial) {
            if (x.getId() == null) assignId(x, ids.incrementAndGet());
            store.put(x.getId(), x);
        }
        return proxy(ProductRepository.class, (p, m, a) -> common(store, ids, m, a));
    }

    public static OrderRepository orders() {
        Map<Long, Order> store = new LinkedHashMap<>();
        AtomicLong ids = new AtomicLong();
        return proxy(OrderRepository.class, (p, m, a) -> {
            switch (m.getName()) {
                case "findByStatut":
                    return store.values().stream().filter(o -> o.getStatut() == a[0]).toList();
                case "countByStatut":
                    return store.values().stream().filter(o -> o.getStatut() == a[0]).count();
                case "findActiveOrders":
                    return store.values().stream()
                            .filter(o -> o.getStatut() != OrderStatus.LIVREE && o.getStatut() != OrderStatus.ANNULEE).toList();
                case "findDelayedOrders": {
                    LocalDate today = (LocalDate) a[0];
                    return store.values().stream()
                            .filter(o -> o.getStatut() != OrderStatus.LIVREE && o.getStatut() != OrderStatus.ANNULEE)
                            .filter(o -> o.getDatePrevueLivraison() != null && o.getDatePrevueLivraison().isBefore(today)).toList();
                }
                default:
                    return common(store, ids, m, a);
            }
        });
    }

    public static AppUserRepository users(AppUser... initial) {
        Map<Long, AppUser> store = new LinkedHashMap<>();
        AtomicLong ids = new AtomicLong();
        for (AppUser u : initial) {
            if (u.getId() == null) assignId(u, ids.incrementAndGet());
            store.put(u.getId(), u);
        }
        return proxy(AppUserRepository.class, (p, m, a) -> {
            switch (m.getName()) {
                case "existsByUsernameIgnoreCase":
                    return store.values().stream().anyMatch(u -> u.getUsername().equalsIgnoreCase((String) a[0]));
                case "existsByUsernameIgnoreCaseAndIdNot":
                    return store.values().stream().anyMatch(u -> u.getUsername().equalsIgnoreCase((String) a[0]) && !u.getId().equals(a[1]));
                case "countByRoleAndEnabledTrue":
                    return store.values().stream().filter(u -> u.getRole() == (Role) a[0] && u.isEnabled()).count();
                case "findByUsernameIgnoreCase":
                    return store.values().stream().filter(u -> u.getUsername().equalsIgnoreCase((String) a[0])).findFirst();
                default:
                    return common(store, ids, m, a);
            }
        });
    }
}
