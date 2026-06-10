package cz.cvut.fel.nss.libraflow.common.model;

/**
 * Loan status within the Saga choreography.
 * <ul>
 *   <li>PENDING - initial state, waiting for confirmation from CatalogService</li>
 *   <li>APPROVED - book successfully reserved in the catalog</li>
 *   <li>REJECTED - book unavailable / error in the Saga</li>
 *   <li>RETURNED - the user returned the book</li>
 * </ul>
 */
public enum OrderStatus {
    PENDING,
    APPROVED,
    REJECTED,
    RETURNED
}