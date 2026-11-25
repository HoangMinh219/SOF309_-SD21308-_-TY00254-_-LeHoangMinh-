package com.polycoffee.Util;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Chuyển một dòng ResultSet thành đối tượng. */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet rs) throws SQLException;
}
