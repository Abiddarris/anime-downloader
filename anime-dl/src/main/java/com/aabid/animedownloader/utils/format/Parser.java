package com.aabid.animedownloader.utils.format;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.aabid.animedownloader.utils.format.Token.Type;

class Parser {

    @NonNull
    static StatementGroup createStatements(@NonNull List<@NonNull Token> tokens) {
        List<@NonNull Token> copyTokens = new ArrayList<>(tokens);
        copyTokens.add(0, new Token('[', Token.Type.BRACKET_START));
        copyTokens.add(new Token(']', Token.Type.BRACKET_END));

        StatementGroup root = createGroupedStatement(copyTokens, '[', ']');
        return createConditionals(root);
    }

    @NonNull
    private static StatementGroup createConditionals(@NonNull StatementGroup group) {
        List<@NonNull Statement> statements = group.getStatements();
        List<@NonNull Statement> statementsWithConditional = new ArrayList<>();
        for (int i = 0; i < statements.size(); i++) {
            Statement statement = statements.get(i);
            if (!(statement instanceof StatementGroup statementGroup)) {
                statementsWithConditional.add(statement);
                continue;
            }

            if (statementsWithConditional.isEmpty()) {
                throw new IllegalArgumentException(String.format(
                        "Expected {...} before %s...%s",
                        statementGroup.getDelimeterPair().getOpening(),
                        statementGroup.getDelimeterPair().getClosing()
                ));
            }

            Statement maybeVariable = statementsWithConditional.remove(statementsWithConditional.size() - 1);
            if (!(maybeVariable instanceof Variable)) {
                throw new IllegalArgumentException(String.format(
                        "Expected {...} before %s...%s",
                        statementGroup.getDelimeterPair().getOpening(),
                        statementGroup.getDelimeterPair().getClosing()
                ));
            }

            StatementGroup statementWithResolvedConditional = createConditionals(statementGroup);
            statementsWithConditional.add(new Conditional(maybeVariable, statementWithResolvedConditional));
        }

        return new StatementGroup(statementsWithConditional, new DelimeterPair('[', ']'));
    }

    @Nullable
    @SuppressWarnings("null")
    private static StatementGroup tryConsumeStatementGroup(List<@NonNull Token> tokens, char opening, char closing) {
        List<@NonNull Token> groupTokens = new ArrayList<>();
        int bracketCount = 0;
        while (!tokens.isEmpty()) {
            Token token = tokens.get(0);
            if (token.getType() == Type.BRACKET_START && token.getCharacter() == opening) {
                bracketCount++;
                groupTokens.add(tokens.remove(0));
            } else if (token.getType() == Type.BRACKET_END && token.getCharacter() == closing) {
                bracketCount--;
                if (bracketCount < 0) {
                    throw new IllegalArgumentException("Illegal " + closing + " character without opening bracket");
                }

                groupTokens.add(tokens.remove(0));
                if (bracketCount == 0) {
                    return createGroupedStatement(groupTokens, opening, closing);
                }
            } else {
                if (bracketCount == 0) {
                    return null;
                }

                groupTokens.add(tokens.remove(0));
            }
        }

        if (bracketCount == 0) {
            return null;
        }

        throw new IllegalArgumentException("Missing " + closing);
    }

    @NonNull
    private static StatementGroup createGroupedStatement(@NonNull List<@NonNull Token> tokens,
                                                         char opening, char closing) {
        tokens.remove(0);
        tokens.remove(tokens.size() - 1);

        List<@NonNull Statement> statements = new ArrayList<>();
        while(!tokens.isEmpty()) {
            Literal literal = tryConsumeLiterals(tokens);
            if (literal != null) {
                statements.add(literal);
                continue;
            }

            Variable variable = tryConsumeVariable(tokens);
            if (variable != null) {
                statements.add(variable);
                continue;
            }

            Statement statementGroup = tryConsumeStatementGroup(tokens, '[', ']');
            if (statementGroup != null) {
                statements.add(statementGroup);
                continue;
            }

            statementGroup = tryConsumeStatementGroup(tokens, '(', ')');
            if (statementGroup != null) {
                statements.add(statementGroup);
                continue;
            }

            throw new AssertionError();
        }
        return new StatementGroup(statements, new DelimeterPair(opening, closing));
    }

    @SuppressWarnings("null")
    @Nullable
    private static Literal tryConsumeLiterals(@NonNull List<@NonNull Token> tokens) {
        StringBuilder literal = new StringBuilder();
        while(!tokens.isEmpty()) {
            Token token = tokens.get(0);
            if (token.getType() != Token.Type.LITERAL) {
                break;
            }

            tokens.remove(0);
            literal.append(token.getCharacter());
        }

        return literal.isEmpty() ? null : new Literal(literal.toString());
    }

    @Nullable
    private static Variable tryConsumeVariable(@NonNull List<@NonNull Token> tokens) {
        StringBuilder variable = new StringBuilder();
        boolean insideBracket = false;
        while (!tokens.isEmpty()) {
            Token token = tokens.get(0);
            if (token.getType() == Type.BRACKET_START && token.getCharacter() == '{') {
                if (insideBracket) {
                    throw new IllegalArgumentException("Illegal { character inside bracket");
                }
                insideBracket = true;

                tokens.remove(0);
            } else if (token.getType() == Type.BRACKET_END && token.getCharacter() == '}') {
                if (!insideBracket) {
                    throw new IllegalArgumentException("Illegal } character without opening bracket");
                }
                insideBracket = false;

                if (variable.isEmpty()) {
                    throw new IllegalArgumentException(String.format("{} block should not be empty"));
                }

                tokens.remove(0);
                return new Variable(variable.toString());
            } else if (token.getType() == Type.LITERAL) {
                if (!insideBracket) {
                    return null;
                }

                variable.append(token.getCharacter());
                tokens.remove(0);
            } else {
                return null;
            }
        }

        throw new IllegalArgumentException("Missing }");
    }
}
