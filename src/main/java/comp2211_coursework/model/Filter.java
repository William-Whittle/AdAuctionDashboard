package comp2211_coursework.model;

/**
 * class for dealing with the filters that are utilised in the dashboard scene and chart scene
 */
public class Filter {
    private final String filterType;
    private final String filterValue;

    /**
     * constructor to initalise the Filter class
     * @param filterType
     * @param filterValue
     */
    public Filter(String filterType, String filterValue) {
        this.filterType = filterType;
        this.filterValue = filterValue;
    }

    /**
     * gets the filter type that holds a String of the filters that have been applied
     * @return
     */
    public String getFilterType() {
        return filterType;
    }

    /**
     * this will get the filter value which is a String for certain parts and will append them accordingly to fit the filter format
     * @return
     */
    public String getFilterValue() {
        return filterValue;
    }
}
