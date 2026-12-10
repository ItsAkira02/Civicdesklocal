package models;

import java.util.Locale;
import java.util.Objects;

public class RequestFilterCriteria {
    private String query;
    private RequestStatus status;
    private ServiceCategory category;

    public RequestFilterCriteria() {
    }

    public RequestFilterCriteria(String query, RequestStatus status, ServiceCategory category) {
        setQuery(query);
        this.status = status;
        this.category = category;
    }

    public static RequestFilterCriteria empty() {
        return new RequestFilterCriteria();
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = (query != null) ? query.trim() : null;
    }

    public String getNormalizedQuery() {
        return hasQuery() ? query.toLowerCase(Locale.ROOT) : "";
    }

    public boolean hasQuery() {
        return query != null && !query.isEmpty();
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public boolean hasStatus() {
        return status != null;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public void setCategory(ServiceCategory category) {
        this.category = category;
    }

    public boolean hasCategory() {
        return category != null;
    }

    public boolean isEmpty() {
        return !hasQuery() && !hasStatus() && !hasCategory();
    }

    public void clear() {
        this.query = null;
        this.status = null;
        this.category = null;
    }

    @Override
    public String toString() {
        return "RequestFilterCriteria{"
                + "query='" + (query != null ? query : "") + '\''
                + ", status=" + status
                + ", category=" + category
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequestFilterCriteria)) return false;
        RequestFilterCriteria that = (RequestFilterCriteria) o;
        return Objects.equals(query, that.query)
                && status == that.status
                && category == that.category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(query, status, category);
    }
}