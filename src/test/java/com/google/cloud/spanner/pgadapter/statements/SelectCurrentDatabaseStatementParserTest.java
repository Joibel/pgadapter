// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.google.cloud.spanner.pgadapter.statements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class SelectCurrentDatabaseStatementParserTest {

  @Test
  public void testParseAlias_withoutAs() {
    assertEquals(
        "current_database",
        SelectCurrentDatabaseStatementParser.parseAlias("select current_database()"));
    assertEquals(
        "current_database",
        SelectCurrentDatabaseStatementParser.parseAlias("SELECT current_database()"));
    assertEquals(
        "current_database",
        SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE()"));
    assertEquals(
        "current_database",
        SelectCurrentDatabaseStatementParser.parseAlias("   SELECT   CURRENT_DATABASE  (  )  "));
  }

  @Test
  public void testParseAlias_withAs() {
    assertEquals(
        "db", SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE() AS db"));
    assertEquals(
        "my_db",
        SelectCurrentDatabaseStatementParser.parseAlias("select current_database() as my_db"));
    // PostgreSQL folds unquoted identifiers to lower case.
    assertEquals(
        "database",
        SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE() AS DATABASE"));
  }

  @Test
  public void testParseAlias_withQuotedAlias() {
    assertEquals(
        "MyDb",
        SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE() AS \"MyDb\""));
    assertEquals(
        "with spaces",
        SelectCurrentDatabaseStatementParser.parseAlias(
            "SELECT CURRENT_DATABASE() AS \"with spaces\""));
  }

  @Test
  public void testParseAlias_returnsNullForNonMatches() {
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias(null));
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias(""));
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("select current_schema()"));
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("select 1"));
    // Missing parentheses.
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE"));
    // Arguments inside parentheses.
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE(1)"));
    // AS keyword without alias identifier.
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE() AS"));
    // Extra trailing content.
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE(), 1"));
    assertNull(
        SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE() AS db, 1"));
    assertNull(
        SelectCurrentDatabaseStatementParser.parseAlias("SELECT CURRENT_DATABASE() FROM foo"));
    // SELECT * FROM CURRENT_DATABASE() is handled elsewhere (exact-match); this parser is scoped
    // to the plain SELECT CURRENT_DATABASE() [AS <alias>] form.
    assertNull(SelectCurrentDatabaseStatementParser.parseAlias("SELECT * FROM CURRENT_DATABASE()"));
  }
}
