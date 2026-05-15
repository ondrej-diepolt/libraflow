package cz.cvut.fel.nss.libraflow.common.model;

/**
 * Stav výpůjčky v rámci Saga choreography.
 * <ul>
 *   <li>PENDING – počáteční stav, čeká na potvrzení z CatalogService</li>
 *   <li>APPROVED – kniha úspěšně rezervována v katalogu</li>
 *   <li>REJECTED – kniha nedostupná / chyba v Saze</li>
 *   <li>RETURNED – uživatel vrátil knihu</li>
 * </ul>
 */
public enum OrderStatus {
    PENDING,
    APPROVED,
    REJECTED,
    RETURNED
}