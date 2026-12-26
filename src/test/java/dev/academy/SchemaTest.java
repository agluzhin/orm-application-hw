package dev.academy;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class SchemaTest extends DatabaseTestSupport {
  @Autowired JdbcTemplate sql;
  @Autowired EntityManagerFactory factory;

  @Test
  void mapsFifteenEntities() {
    assertThat(factory.getMetamodel().getEntities()).hasSize(15);
  }

  @Test
  void buildsSixteenTables() {
    assertThat(
            sql.queryForObject(
                "select count(*) from information_schema.tables where table_schema='public'",
                Integer.class))
        .isEqualTo(16);
  }

  @Test
  void createsForeignKeys() {
    assertThat(
            sql.queryForObject(
                "select count(*) from information_schema.table_constraints where"
                    + " table_schema='public' and constraint_type='FOREIGN KEY'",
                Integer.class))
        .isEqualTo(19);
  }
}
