package cz.cvut.fel.nss.libraflow.common.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Generic wrapper for a paginated REST response.
 *
 * <p>A technology-neutral page envelope (independent of Spring Data's Page) so the
 * API contract does not leak the underlying pagination implementation.
 * {@code totalPages} is derived from {@code totalElements} and {@code size}.</p>
 *
 * @param <T> the type of the items contained in the page
 */
public class PageResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public PageResponse() {}

    public PageResponse(List<T> content, int page, int size, long totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
    }

    public List<T> getContent() { return content; }
    public void setContent(List<T> content) { this.content = content; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}