export type Role = 'ADMIN' | 'MANAGER' | 'OPERATOR' | 'USER';
export type OrderStatus = 'CREEE' | 'EN_PRODUCTION' | 'CONTROLE_QUALITE' | 'PRETE_A_LIVRER' | 'LIVREE' | 'ANNULEE';
export type OrderPriority = 'NORMALE' | 'URGENTE' | 'TRES_URGENTE';
export type StepType = 'COUPE' | 'COUTURE' | 'FINITION' | 'CONTROLE_QUALITE';
export type StepStatus = 'NON_COMMENCEE' | 'EN_COURS' | 'TERMINEE' | 'BLOQUEE';
export type QualityStatus = 'EN_ATTENTE' | 'CONFORME' | 'NON_CONFORME';

export const ROLES: Role[] = ['ADMIN', 'MANAGER', 'OPERATOR', 'USER'];
export const ORDER_STATUSES: OrderStatus[] = ['CREEE', 'EN_PRODUCTION', 'CONTROLE_QUALITE', 'PRETE_A_LIVRER', 'LIVREE', 'ANNULEE'];
export const PRIORITIES: OrderPriority[] = ['NORMALE', 'URGENTE', 'TRES_URGENTE'];

export interface CurrentUser { username: string; role: Role; }

export interface Page<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Client {
  id: number; nom: string; email: string; telephone: string; adresse: string | null; nombreCommandes: number;
}
export interface ClientRequest { nom: string; email: string; telephone: string; adresse: string | null; }

export interface Product { id: number; reference: string; nom: string; typeTissu: string; prixUnitaire: number; }
export interface ProductRequest { reference: string; nom: string; typeTissu: string; prixUnitaire: number | null; }

export interface AppUser { id: number; username: string; role: Role; enabled: boolean; }
export interface UserRequest { username: string; password?: string | null; role: Role; enabled: boolean; }

export interface ProductionStep {
  id: number;
  stepType: StepType;
  stepStatus: StepStatus;
  responsable: string | null;
  dateDebut: string | null;
  dateFinPrevue: string | null;
  dateFinReelle: string | null;
  quantiteTraitee: number | null;
  commentaire: string | null;
  dureePrevueJours: number | null;
  dureeReelleJours: number | null;
  enRetard: boolean;
  ecartQuantite: number | null;
}

export interface OrderLine {
  id: number;
  produitNom: string;
  produitReference: string;
  quantite: number;
  taille: string;
  couleur: string;
  prixUnitaire: number | null;
  quantiteProduite: number | null;
}

export interface Order {
  id: number;
  numeroCommande: string;
  clientNom: string;
  dateCommande: string;
  datePrevueLivraison: string;
  priorite: OrderPriority;
  statut: OrderStatus;
  statusQualite: QualityStatus;
  steps: ProductionStep[];
  lignes: OrderLine[];
  enRetard: boolean;
  retardJours: number | null;
  risqueRetard: boolean;
  quantiteTotaleCommandee: number;
  quantiteProduite: number;
  montantTotal: number;
  dateLivraisonReelle: string | null;
  dateLivraisonPrevisionnelle: string | null;
  retardPrevisionnelJours: number | null;
  dureePrevueJours: number | null;
  dureeReelleJours: number | null;
  remarquesQualite: string | null;
  alertes: string[];
}

export interface OrderStatistics {
  total: number;
  enProduction: number;
  livrees: number;
  enRetard: number;
  enRisque: number;
  parStatut: Record<string, number>;
  parPriorite: Record<string, number>;
  chargeParEtape: Record<string, number>;
  tauxConformite: number;
  quantiteCommandee: number;
  quantiteProduite: number;
  tauxLivraisonATemps: number;
  retardMoyenLivraisonsJours: number;
  chiffreAffairesLivre: number;
}

export interface OrderLineRequest { productId: number | null; quantite: number | null; taille: string; couleur: string; }
export interface CreateOrderRequest {
  clientId: number | null;
  datePrevueLivraison: string;
  priorite: OrderPriority;
  lines: OrderLineRequest[];
}
export interface UpdateOrderRequest { datePrevueLivraison: string; priorite: OrderPriority; }
export interface CompleteStepRequest { quantiteTraitee: number | null; responsable: string; commentaire: string | null; }
export interface QualityControlRequest { status: QualityStatus; remarques: string | null; }

export interface OrderFilters {
  status?: string; priority?: string; numero?: string; livraisonDu?: string; livraisonAu?: string;
  sort: string; dir: 'asc' | 'desc'; page: number;
}
