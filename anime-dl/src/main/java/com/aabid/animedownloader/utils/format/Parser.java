package com.aabid.animedownloader.utils.format;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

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
        return attachStatementGroupToVariable(root);
    }

    @NonNull
    private static StatementGroup attachStatementGroupToVariable(@NonNull StatementGroup group) {
        List<@NonNull Statement> statements = group.getStatements();
        List<@NonNull Statement> result = new ArrayList<>();
        for (int i = 0; i < statements.size(); i++) {
            Statement statement = statements.get(i);
            if (!(statement instanceof StatementGroup ifBlock)) {
                result.add(statement);
                continue;
            }

            if (result.isEmpty()) {
                throw new IllegalArgumentException(String.format(
                        "Expected {...} before %s...%s",
                        ifBlock.getDelimeterPair().getOpening(),
                        ifBlock.getDelimeterPair().getClosing()
                ));
            }

            Statement maybeVariable = result.remove(result.size() - 1);
            if (!(maybeVariable instanceof Variable)) {
                throw new IllegalArgumentException(String.format(
                        "Expected {...} before %s...%s",
                        ifBlock.getDelimeterPair().getOpening(),
                        ifBlock.getDelimeterPair().getClosing()
                ));
            }

            StatementGroup elseBlock = null;
            if (i + 1 < statements.size()) {
                Statement nextStatement = statements.get(i + 1);
                elseBlock = (nextStatement instanceof StatementGroup) ? (StatementGroup)nextStatement : null;

                if (elseBlock != null) i++;
            }

            ifBlock = attachStatementGroupToVariable(ifBlock);
            if (elseBlock != null) {
                elseBlock = attachStatementGroupToVariable(elseBlock);
            }

            result.add(new Conditional(maybeVariable, ifBlock, elseBlock));
        }

        return new StatementGroup(result, new DelimeterPair('[', ']'));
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

                return createVariable(variable.toString());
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

    private static @NonNull Variable createVariable(String str) {
        String[] variableStrings = str.split(Pattern.quote("|"));
        if (variableStrings.length == 0) {
            throw new IllegalArgumentException("Variable expression cannot contain only fallback delimiters");
        }

        if (variableStrings.length == 1) {
            if (str.contains("|")) {
                throw new IllegalArgumentException("Fallback expression must contain at least two variables: " + str);
            }

            return new TransformableVariable(str);
        }

        List<@NonNull TransformableVariable> variables = Stream.of(variableStrings)
            .map(TransformableVariable::new)
            .toList();

        return new VariableWithFallback(variables);
    }
}