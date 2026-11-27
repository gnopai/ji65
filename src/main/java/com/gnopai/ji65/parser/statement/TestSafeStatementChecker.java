package com.gnopai.ji65.parser.statement;

public class TestSafeStatementChecker implements StatementVisitor<Boolean> {
    @Override
    public Boolean visit(InstructionStatement instructionStatement) {
        return false;
    }

    @Override
    public Boolean visit(LabelStatement labelStatement) {
        return false;
    }

    @Override
    public Boolean visit(UnnamedLabelStatement unnamedLabelStatement) {
        return false;
    }

    @Override
    public Boolean visit(LocalLabelStatement localLabelStatement) {
        return false;
    }

    @Override
    public Boolean visit(DirectiveStatement directiveStatement) {
        return false;
    }

    @Override
    public Boolean visit(AssignmentStatement assignmentStatement) {
        return false;
    }

    @Override
    public Boolean visit(MultiStatement multiStatement) {
        return multiStatement.getStatements()
                .stream()
                .allMatch(statement -> statement.accept(this));
    }

    @Override
    public Boolean visit(TestStatement testStatement) {
        return true;
    }
}
