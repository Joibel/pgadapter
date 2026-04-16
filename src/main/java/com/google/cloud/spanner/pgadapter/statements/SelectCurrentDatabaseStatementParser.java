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

import com.google.api.core.InternalApi;
import javax.annotation.Nullable;

/**
 * Parser for {@code SELECT CURRENT_DATABASE() [AS <alias>]} statements. These statements are
 * intercepted locally by PGAdapter and never sent to Cloud Spanner. This parser allows any
 * (optionally quoted) trailing alias instead of requiring one of a fixed set of SQL strings.
 */
@InternalApi
public class SelectCurrentDatabaseStatementParser {

  private SelectCurrentDatabaseStatementParser() {}

  /**
   * Returns the column alias to use if {@code sql} is a {@code SELECT CURRENT_DATABASE() [AS
   * <alias>]} statement, or {@code null} if the statement does not match that pattern.
   */
  @Nullable
  public static String parseAlias(String sql) {
    if (sql == null) {
      return null;
    }
    SimpleParser parser = new SimpleParser(sql);
    if (!parser.eatKeyword("select")) {
      return null;
    }
    if (!parser.eatKeyword("current_database")) {
      return null;
    }
    if (!parser.eatToken("(")) {
      return null;
    }
    if (!parser.eatToken(")")) {
      return null;
    }
    String alias = "current_database";
    if (parser.eatKeyword("as")) {
      String aliasIdentifier = parser.readIdentifierPart();
      if (aliasIdentifier == null) {
        return null;
      }
      String folded = SimpleParser.unquoteOrFoldIdentifier(aliasIdentifier);
      if (folded == null) {
        return null;
      }
      alias = folded;
    }
    if (parser.hasMoreTokens()) {
      return null;
    }
    return alias;
  }
}
