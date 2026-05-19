/**
 * A Dervied class that represents the if, elseif, and else statements in the SILLY Programming language.
 * This is connected to the Statement class.
 * 
 * Parses and executes conditional branching with any of one of the grammars shown in SAMPLE CODE:
 *    if <expression> then
 *     <statements>
 *    [else if <expression> then
 *      <statements>]
 *     [else
 *       <statements>]
 *     endif
 * 
 * The test expression for each branch evaluates to a Boolean value.
 * If the syntax does not follow the gramar rules, syntax exception errors will be thrown.
 * If the test expression does not evaluate to a Boolean, a runtime exception error is thrown.
 * BREAK and EXIT Statuses are propogated up from executed blocks. 
 * 
 * @author Hayden Zhang
 * @version 2/26/26
 */

import java.util.ArrayList;

public class If extends Statement{
    private ArrayList<Expression> tests;
    private ArrayList<ArrayList<Statement>> blocks; // each if or elseif branch body is a list of statements
    private ArrayList<Statement> elseBlock;

    public If(TokenStream input) throws Exception {
        tests = new ArrayList<>();
        blocks = new ArrayList<>();
        elseBlock = null;

        // expects "if"
        Token tok = input.next();
        if (!tok.toString().equals("if")) {
            throw new Exception("SYNTAX ERROR: expected 'if'");
        }

        // parse first condition 
        tests.add(new Expression(input)); 

        // expects "then"
        if (!input.hasNext() || !input.lookAhead().toString().equals("then")) {
            throw new Exception("SYNTAX ERROR: expected'if'");
        }
        input.next();

        // parse first block until elseif/else/endif
        blocks.add(readBlock(input));

        // parse zero or more elseif branches
        while (input.hasNext() && input.lookAhead().toString().equals("elseif")) {
            input.next(); // consumes elseif

            tests.add(new Expression(input));

            if (!input.hasNext() || !input.lookAhead().toString().equals("then")) {
                throw new Exception("SYNTAX ERROR: expected 'then' after elseif condition");
            }
            input.next();

            blocks.add(readBlock(input));
        }
        // else statement
        
        if (input.hasNext() && input.lookAhead().toString().equals("else")) {
            input.next(); // consume else
            elseBlock = readBlock(input);
        }

        // ends with endif
        if (!input.hasNext() || !input.lookAhead().toString().equals("endif")) {
            throw new Exception("SYNTAX ERROR: missing 'endif'");
        }
        input.next();

    }
    
    @Override
    public Statement.Status execute() throws Exception {
        // Evaluate the if & elseif conditions in order
        for (int i = 0; i < tests.size(); i++) {
            DataValue testVal = tests.get(i).evaluate();

            // the runtime type check is Boolean
            if (testVal.getType() != DataValue.Type.BOOLEAN) {
                throw new Exception("RUNTIME ERROR: if/elseif test must evaluate to a Boolean");
            }

            boolean b = (Boolean)testVal.getValue();
            if(b) {
                return executeBlock(blocks.get(i)); // NOTE: this propogates BREAK/EXIT
            }
        }

        // no condition matched; run else if present
        if (elseBlock != null) {
            return executeBlock(elseBlock);
        }

        return Statement.Status.OK;
    }

    @Override
    public String toString() {
        String str = "if " + tests.get(0) + " then\n";
        str += Statement.indent(blockToString(blocks.get(0)));

        for (int i = 1; i < tests.size(); i++) {
            str += "\nelseif " + tests.get(i) + " then\n";
            str += Statement.indent(blockToString(blocks.get(i)));
        }

        if (elseBlock != null) {
            str += "\nelse\n";
            str += Statement.indent(blockToString(elseBlock));
        }

        str += "\nendif";
        return str;
    }
    
    // Helper Methods

    /**
     * Reads statements until elseif / else / endif (without consuming the stop token)
     * Used internally during parsing to build each branch body.
     * 
     * @param stmts the list of statements to execute
     * @return BREAK if a break was encountered, EXIT if an exit was encountered
     * @throws Exception if a runtime error happens
     */
    private ArrayList<Statement> readBlock(TokenStream input) throws Exception {
        ArrayList<Statement> stmts = new ArrayList<Statement>();

        while(input.hasNext()) {
            String next = input.lookAhead().toString();

            if (next.equals("elseif") || next.equals("else") || next.equals("endif")) {
                break;
            }

            stmts.add(Statement.getStatement(input));
        }
        return stmts;
    }

    /**
     * Executes a block of statements and propogates BREAK & EXIT status.
     * Stops execution of the block early if a BREAK or EXIT is encountered.
     * 
     * @param stmts the list of statements to execute
     * @return BREAK if a break was encountered, EXIT if an exit was encountered
     * @throws Exception if a runtime error happens
     */
    private Statement.Status executeBlock(ArrayList<Statement> stmts) throws Exception {
        for (Statement s : stmts) {
            Statement.Status status = s.execute();

            if (status == Statement.Status.BREAK) {
                return Statement.Status.BREAK;
            }
            if (status == Statement.Status.EXIT) {
                return Statement.Status.EXIT;
            }
        }

        return Statement.Status.OK;
    }

    /**
     * Converts a block of statements to a String for pretty printing.
     * 
     * @param stmts the list of statements to convert
     * @return the String representation of the block
     */
    private String blockToString(ArrayList<Statement> stmts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <stmts.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(stmts.get(i).toString());
        }
        return sb.toString();
    }


}
