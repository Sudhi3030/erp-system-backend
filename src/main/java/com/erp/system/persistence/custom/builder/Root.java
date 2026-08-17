package com.erp.system.persistence.custom.builder;


import com.erp.system.persistence.custom.constants.JoinType;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.relational.core.mapping.Table;

import java.lang.reflect.Field;

@Getter
@Setter
@ToString
public class Root<T> {

    private String alias;

    private Column sourceColumn;

    private Column targetColumn;

    private JoinType joinType;

    private Predicate joinPredicates;

    private final Class<T> clazz;

    public Root(Class<T> clazz) {
        this.clazz = clazz;
    }

    public String getTable() {
        if (clazz.isAnnotationPresent(Table.class)) {
            Table tableAnnotation = clazz.getAnnotation(Table.class);
            return tableAnnotation.value();
        } else return toSnakeCase(clazz.getSimpleName());
    }

    private String toSnakeCase(String attributeName) {
        return attributeName
                .replaceAll("([a-z])([A-Z]+)", "$1_$2")
                .toLowerCase();
    }

    public void joinConditions(Predicate predicate) {
        joinPredicates = predicate;
    }

    public Column get(String attributeName) {
        Field field;
        try {
            field = clazz.getDeclaredField(attributeName);
        } catch (NoSuchFieldException e) {
            field = getSuperClassField(attributeName);
        }
        String columnName = field.isAnnotationPresent(org.springframework.data.relational.core.mapping.Column.class)
                ? field.getAnnotation(org.springframework.data.relational.core.mapping.Column.class).value()
                : toSnakeCase(attributeName);
        return Column.builder().columnName(getAlias() + "." + columnName).build();
    }

    private Field getSuperClassField(String attributeName) {
        try {
            if (clazz.getSuperclass() == null) throw new NoSuchFieldException();
            return clazz.getSuperclass().getDeclaredField(attributeName);
        } catch (NoSuchFieldException | SecurityException ex) {
            throw new IllegalArgumentException("No Such Field : " + attributeName);
        }
    }

    public Column get() {
        return Column.builder().columnName(getAlias() + "." + "*").build();
    }

    public Column get(String attributeName, @NotEmpty String alias) {
        return Column.builder().columnName(get(attributeName).columnName()).alias(alias).build();
    }

    public Column count(String attributeName) {
        return Column.builder().columnName(String.format(" COUNT (%s) ", get(attributeName).columnName())).build();
    }

    public Column count(String attributeName, @NotEmpty String alias) {
        return Column.builder().columnName(String.format(" COUNT (%s) ", get(attributeName).columnName())).alias(alias).build();
    }

    public Column toChar(String attributeName, @NotEmpty String format) {
        return Column.builder().columnName(String.format(" TO_CHAR (%s , '%s') ", get(attributeName).columnName(), format)).build();
    }

    public Column toChar(String attributeName, @NotEmpty String format, @NotEmpty String alias) {
        return Column.builder().columnName(String.format(" TO_CHAR (%s , '%s') ", get(attributeName).columnName(), format)).alias(alias).build();
    }

}
