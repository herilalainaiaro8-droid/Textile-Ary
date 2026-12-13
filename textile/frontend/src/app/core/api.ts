import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import {
  AppUser, Client, ClientRequest, CompleteStepRequest, CreateOrderRequest, Order, OrderFilters,
  OrderStatistics, Page, Product, ProductRequest, QualityControlRequest, StepType, UpdateOrderRequest, UserRequest
} from './models';

/**
 * Normalise une page Spring Data : accepte le format classique (totalPages à la racine)
 * comme le format "VIA_DTO" ({ content, page: { number, size, totalElements, totalPages } }).
 */
function toPage<T>(raw: any): Page<T> {
  const meta = raw?.page ?? raw ?? {};
  return {
    content: raw?.content ?? [],
    number: meta.number ?? 0,
    size: meta.size ?? 0,
    totalElements: meta.totalElements ?? 0,
    totalPages: meta.totalPages ?? 0
  };
}

@Injectable({ providedIn: 'root' })
export class OrderApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/orders';

  search(f: OrderFilters, size = 10): Observable<Page<Order>> {
    let params = new HttpParams().set('page', f.page).set('size', size)
      .append('sort', `${f.sort},${f.dir}`).append('sort', 'id,desc');
    if (f.status) { params = params.set('status', f.status); }
    if (f.priority) { params = params.set('priority', f.priority); }
    if (f.numero) { params = params.set('numero', f.numero); }
    if (f.livraisonDu) { params = params.set('livraisonDu', f.livraisonDu); }
    if (f.livraisonAu) { params = params.set('livraisonAu', f.livraisonAu); }
    return this.http.get<Page<Order>>(this.base, { params }).pipe(map(p => toPage<Order>(p)));
  }
  get(id: number): Observable<Order> { return this.http.get<Order>(`${this.base}/${id}`); }
  create(req: CreateOrderRequest): Observable<Order> { return this.http.post<Order>(this.base, req); }
  update(id: number, req: UpdateOrderRequest): Observable<Order> { return this.http.put<Order>(`${this.base}/${id}`, req); }
  cancel(id: number): Observable<Order> { return this.http.post<Order>(`${this.base}/${id}/cancel`, {}); }
  startProduction(id: number): Observable<Order> { return this.http.post<Order>(`${this.base}/${id}/production/start`, {}); }
  completeStep(id: number, step: StepType, req: CompleteStepRequest): Observable<Order> {
    return this.http.post<Order>(`${this.base}/${id}/production/steps/${step}/complete`, req);
  }
  qualityControl(id: number, req: QualityControlRequest): Observable<Order> {
    return this.http.post<Order>(`${this.base}/${id}/quality-control`, req);
  }
  rework(id: number): Observable<Order> { return this.http.post<Order>(`${this.base}/${id}/production/rework`, {}); }
  deliver(id: number): Observable<Order> { return this.http.post<Order>(`${this.base}/${id}/delivery`, {}); }

  dashboard(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/dashboard`); }
  delayed(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/delayed`); }
  atRisk(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/at-risk`); }
  qualityQueue(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/quality-queue`); }
  deliveryQueue(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/delivery-queue`); }
  delivered(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/delivered`); }
  statistics(): Observable<OrderStatistics> { return this.http.get<OrderStatistics>(`${this.base}/statistics`); }
  responsables(): Observable<string[]> { return this.http.get<string[]>(`${this.base}/responsables`); }
}

@Injectable({ providedIn: 'root' })
export class ClientApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/clients';

  search(nom: string, page: number, size = 10): Observable<Page<Client>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'nom,asc');
    if (nom) { params = params.set('nom', nom); }
    return this.http.get<Page<Client>>(this.base, { params }).pipe(map(p => toPage<Client>(p)));
  }
  get(id: number): Observable<Client> { return this.http.get<Client>(`${this.base}/${id}`); }
  create(req: ClientRequest): Observable<Client> { return this.http.post<Client>(this.base, req); }
  update(id: number, req: ClientRequest): Observable<Client> { return this.http.put<Client>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class ProductApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/products';

  search(q: string, page: number, size = 10): Observable<Page<Product>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'nom,asc');
    if (q) { params = params.set('q', q); }
    return this.http.get<Page<Product>>(this.base, { params }).pipe(map(p => toPage<Product>(p)));
  }
  get(id: number): Observable<Product> { return this.http.get<Product>(`${this.base}/${id}`); }
  create(req: ProductRequest): Observable<Product> { return this.http.post<Product>(this.base, req); }
  update(id: number, req: ProductRequest): Observable<Product> { return this.http.put<Product>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class UserApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/admin/users';

  search(username: string, page: number, size = 10): Observable<Page<AppUser>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'username,asc');
    if (username) { params = params.set('username', username); }
    return this.http.get<Page<AppUser>>(this.base, { params }).pipe(map(p => toPage<AppUser>(p)));
  }
  get(id: number): Observable<AppUser> { return this.http.get<AppUser>(`${this.base}/${id}`); }
  create(req: UserRequest): Observable<AppUser> { return this.http.post<AppUser>(this.base, req); }
  update(id: number, req: UserRequest): Observable<AppUser> { return this.http.put<AppUser>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}
