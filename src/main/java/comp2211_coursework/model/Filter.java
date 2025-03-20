package comp2211_coursework.model;

public class Filter {
    private final String filterType;
    private final String filterValue;

    public Filter(String filterType, String filterValue) {
        this.filterType = filterType;
        this.filterValue = filterValue;
    }

    public String getFilterType() {
        return filterType;
    }

    public String getFilterValue() {
        return filterValue;
    }
}
