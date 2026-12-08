package com.ambrosia.loans.database.system.prepared_query;

import com.ambrosia.loans.Ambrosia;
import com.ambrosia.loans.database.system.init.InitWarmQueryCache;
import io.ebean.DB;
import io.ebean.Query;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

public class PreparedQuery<T, R> {

    private static final Executor EXECUTOR = Ambrosia.get().executorVirtual();
    private final Class<T> beanType;
    private final String nativeSql;
    private final Function<Query<T>, R> queryToOutput;
    private final AtomicBoolean PRIMARY_QUERY_READY = new AtomicBoolean(true);
    private Query<T> query;

    /**
     * The main benefit this class serves towards performance is purely due to running the query 5 times to encourage the query to be
     * cached.
     *
     * @param beanType                 The output class type
     * @param nativeSql                "where status = ? and name = ?";
     * @param queryToOutput            Convert Query<T> to the output (such as findList() or findOne())
     * @param preparingQueryParameters The parameters to use in an initial query that's executed initially to encourage the DB server
     *                                 to keep the statement prepared
     */
    public PreparedQuery(Class<T> beanType, String nativeSql, Function<Query<T>, R> queryToOutput,
        Object... preparingQueryParameters) {
        this.beanType = beanType;
        this.nativeSql = nativeSql;
        this.queryToOutput = queryToOutput;
        this.query = DB.findNative(beanType, nativeSql);
        InitWarmQueryCache.addQueryToCaching(() -> this.execute(preparingQueryParameters));
    }

    public static <T, R> PreparedQueryBuilderParametersPhase<T> builder(Class<T> beanType, String nativeSql) {
        return new PreparedQueryBuilder<>(beanType, nativeSql);
    }

    public R execute(Object... parameters) {
        boolean usingPrimaryQuery;
        synchronized (PRIMARY_QUERY_READY) {
            usingPrimaryQuery = PRIMARY_QUERY_READY.getAndSet(false);
        }
        if (!usingPrimaryQuery) {
            Query<T> createdQuery = DB.findNative(beanType, nativeSql);
            return execute(parameters, createdQuery);
        }
        try {
            return execute(parameters, query);
        } finally {
            EXECUTOR.execute(this::restorePrimaryQuery);
        }
    }

    private R execute(Object[] parameters, Query<T> query) {
        int i = 0;
        while (i < parameters.length) {
            Object parameter = parameters[i++];
            query.setParameter(i, parameter);
        }
        return queryToOutput.apply(query);
    }

    private void restorePrimaryQuery() {
        this.query = DB.findNative(beanType, nativeSql);
        synchronized (PRIMARY_QUERY_READY) {
            PRIMARY_QUERY_READY.set(true);
        }
    }

    public interface PreparedQueryBuilderMapReturnPhase<T> {

        <R> PreparedQuery<T, R> setMapReturn(Function<Query<T>, R> queryToOutput);

        default PreparedQuery<T, List<T>> setFindList() {
            return setMapReturn(Query::findList);
        }

        default PreparedQuery<T, T> setFindOne() {
            return setMapReturn(Query::findOne);
        }
    }

    public interface PreparedQueryBuilderParametersPhase<T> {

        PreparedQueryBuilderMapReturnPhase<T> bindParameters(Object... parameters);
    }

    public static class PreparedQueryBuilder<T> implements
        PreparedQueryBuilderParametersPhase<T>,
        PreparedQueryBuilderMapReturnPhase<T> {

        private final Class<T> beanType;
        private final String nativeSql;
        private Object[] parameters;

        public PreparedQueryBuilder(Class<T> beanType, String nativeSql) {
            this.beanType = beanType;
            this.nativeSql = nativeSql;
        }

        @Override
        public <R> PreparedQuery<T, R> setMapReturn(Function<Query<T>, R> queryToOutput) {
            return new PreparedQuery<>(beanType, nativeSql, queryToOutput, parameters);
        }

        @Override
        public PreparedQueryBuilderMapReturnPhase<T> bindParameters(Object... parameters) {
            this.parameters = parameters;
            return this;
        }
    }
}
