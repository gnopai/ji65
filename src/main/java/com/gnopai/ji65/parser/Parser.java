package com.gnopai.ji65.parser;

import com.gnopai.ji65.DirectiveType;
import com.gnopai.ji65.parser.expression.Expression;
import com.gnopai.ji65.parser.expression.InfixParselet;
import com.gnopai.ji65.parser.statement.Statement;
import com.gnopai.ji65.scanner.Token;
import com.gnopai.ji65.scanner.TokenType;

import java.util.ArrayList;
import java.util.List;

/**
 * A Pratt-style parser for creating statements and expressions out of tokens.
 */
public class Parser {
    private final ParseletFactory parseletFactory;
    private final TokenStream tokenStream;

    public Parser(ParseletFactory parseletFactory, TokenStream tokenStream) {
        this.parseletFactory = parseletFactory;
        this.tokenStream = tokenStream;
    }

    public List<Statement> parse() {
        List<Statement> statements = new ArrayList<>();
        Token token = nextNonEndOfLineToken();
        while (token != null && !TokenType.EOF.equals(token.getType())) {
            statements.add(statement(token));
            token = nextNonEndOfLineToken();
        }
        return List.copyOf(statements);
    }

    public Statement statement() {
        return statement(nextNonEndOfLineToken());
    }

    private Statement statement(Token token) {
        return parseletFactory.getStatementParselet(token.getType())
                .map(statementParselet -> statementParselet.parse(token, this))
                .orElseThrow(() -> error(token));
    }

    private Token nextNonEndOfLineToken() {
        Token token = tokenStream.consume();
        while (token != null && TokenType.EOL.equals(token.getType())) {
            token = tokenStream.consume();
        }
        return token;
    }

    public Expression expression() {
        return expression(Precedence.lowest());
    }

    public Expression expression(Precedence precedence) {
        Token firstToken = tokenStream.consume();

        Expression expression = parsePrefixExpression(firstToken);
        Precedence nextTokenPrecedence = getPrecedence(tokenStream.peek());

        while (precedence.isLowerThan(nextTokenPrecedence)) {
            Token currentToken = tokenStream.consume();
            expression = parseInfixExpression(currentToken, expression);
            nextTokenPrecedence = getPrecedence(tokenStream.peek());
        }

        return expression;
    }

    private Expression parsePrefixExpression(Token token) {
        return parseletFactory.getPrefixParselet(token.getType())
                .map(prefixParselet -> prefixParselet.parse(token, this))
                .orElseThrow(() -> error(token));
    }

    private Expression parseInfixExpression(Token token, Expression leftExpression) {
        return parseletFactory.getInfixParselet(token.getType())
                .map(infixParselet -> infixParselet.parse(token, leftExpression, this))
                .orElseThrow(() -> error(token));
    }

    private Precedence getPrecedence(Token token) {
        return parseletFactory.getInfixParselet(token.getType())
                .map(InfixParselet::getPrecedence)
                .orElse(Precedence.lowest());
    }

    private ParseException error(Token token) {
        //String message = String.format("Failed to parse token of type \"%s\": \"%s\"", token.getType(), token.getValue());
        String message = String.format("Failed to parse token of type \"%s\"", token.getType(), token.getValue());
        return tokenStream.error(token, message);
    }

    public ParseException error(String message) {
        return tokenStream.error(message);
    }

    public Token consume() {
        return tokenStream.consume();
    }

    public Token consume(TokenType tokenType, String errorMessage) {
        return tokenStream.consume(tokenType, errorMessage);
    }

    public String consumeString(String errorMessage) {
        return tokenStream.consumeString(errorMessage);
    }

    public boolean match(TokenType tokenType) {
        return tokenStream.match(tokenType);
    }

    public boolean matchEndOfLine() {
        return tokenStream.match(List.of(TokenType.EOL, TokenType.EOF));
    }

    public void consumeEndOfLine() {
        tokenStream.consume(List.of(TokenType.EOL, TokenType.EOF), "Expected end of line");
    }

    public boolean matchDirective(DirectiveType directiveType) {
        return tokenStream.match(TokenType.DIRECTIVE, directiveType);
    }

    public TokenType peekNextTokenType() {
        return tokenStream.peek().getType();
    }
}
