@SuppressWarnings("requires-transitive-automatic")
open module data {
    requires transitive java.naming;
    requires transitive java.sql;

    requires transitive org.postgresql.jdbc;

    exports data.executors;
    exports data.models;
    exports data.services;
}
