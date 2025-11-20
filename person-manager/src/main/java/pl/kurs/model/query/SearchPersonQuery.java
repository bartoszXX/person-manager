package pl.kurs.model.query;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class SearchPersonQuery {
    private List<QueryCriteria> criteria;

    @Getter
    @Setter
    @ToString
    public static class QueryCriteria {
        private String key;
        private String operation;
        private Object value;
    }

}
