package com.projet.textile.dto.response;

import java.util.LinkedHashMap;
import java.util.Map;

public class OrderStatisticsResponse {
    private long total;
    private long enProduction;
    private long livrees;
    private long enRetard;
    private long enRisque;
    private Map<String, Long> parStatut;
    private Map<String, Long> parPriorite = new LinkedHashMap<>();
    private Map<String, Long> chargeParEtape = new LinkedHashMap<>();
    private double tauxConformite;
    private long quantiteCommandee;
    private long quantiteProduite;
    private double tauxLivraisonATemps;
    private double retardMoyenLivraisonsJours;
    private double chiffreAffairesLivre;

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getEnProduction() { return enProduction; }
    public void setEnProduction(long enProduction) { this.enProduction = enProduction; }
    public long getLivrees() { return livrees; }
    public void setLivrees(long livrees) { this.livrees = livrees; }
    public long getEnRetard() { return enRetard; }
    public void setEnRetard(long enRetard) { this.enRetard = enRetard; }
    public long getEnRisque() { return enRisque; }
    public void setEnRisque(long enRisque) { this.enRisque = enRisque; }
    public Map<String, Long> getParStatut() { return parStatut; }
    public void setParStatut(Map<String, Long> parStatut) { this.parStatut = parStatut; }
    public Map<String, Long> getParPriorite() { return parPriorite; }
    public void setParPriorite(Map<String, Long> parPriorite) { this.parPriorite = parPriorite; }
    public Map<String, Long> getChargeParEtape() { return chargeParEtape; }
    public void setChargeParEtape(Map<String, Long> chargeParEtape) { this.chargeParEtape = chargeParEtape; }
    public double getTauxConformite() { return tauxConformite; }
    public void setTauxConformite(double tauxConformite) { this.tauxConformite = tauxConformite; }
    public long getQuantiteCommandee() { return quantiteCommandee; }
    public void setQuantiteCommandee(long quantiteCommandee) { this.quantiteCommandee = quantiteCommandee; }
    public long getQuantiteProduite() { return quantiteProduite; }
    public void setQuantiteProduite(long quantiteProduite) { this.quantiteProduite = quantiteProduite; }
    public double getTauxLivraisonATemps() { return tauxLivraisonATemps; }
    public void setTauxLivraisonATemps(double tauxLivraisonATemps) { this.tauxLivraisonATemps = tauxLivraisonATemps; }
    public double getRetardMoyenLivraisonsJours() { return retardMoyenLivraisonsJours; }
    public void setRetardMoyenLivraisonsJours(double retardMoyenLivraisonsJours) { this.retardMoyenLivraisonsJours = retardMoyenLivraisonsJours; }
    public double getChiffreAffairesLivre() { return chiffreAffairesLivre; }
    public void setChiffreAffairesLivre(double chiffreAffairesLivre) { this.chiffreAffairesLivre = chiffreAffairesLivre; }
}
