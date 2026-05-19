import java.util.ArrayList; 
/**
 * This is a derived class that represents a subroutine call statement in the SILLY language.
 * 
 * Syntax: call NAME(expr 1 expr 2)
 * 
 * This is what happens when exeuted: 
 * 
 * Looks up subroutine by name in memory space and evaluates and verifies each argument expression in parameter counts and CURRENT scope.
 * Declares each parameter as a local variable and executes the subroutine body as well as creating a brand new ISOLATED scope.
 * It also tears down the isolated scope before returning
 * 
 * @author Hayden Zhang
 * @version 3/21/26
 */
public class Call extends Statement{
    private Token name;
    private  ArrayList<Expression> args; 

    /**
     * Reads a subroutine call from the token stream
     * Expeccted format: call NAME (expr1 expr2...)
     * 
     * @param input the TokenStream 
     * @throws Exception if the syntax is malformed 
     */
    public Call(TokenStream input) throws Exception {
        //Consumes the call keyword
        if (!input.next().toString().equals("call")) {
            throw new Exception("SYNTAX ERROR: Malformed call statement");
        }

        // Read the subroutine name
        this.name = input.next();
        if(this.name.getType() != Token.Type.IDENTIFIER) {
            throw new Exception("SYNTAX ERROR: Expected subroutine name after 'call'");
        }

        // Consumes the opening parenthesis
        if (!input.next().toString().equals("(")) {
            throw new Exception("SYNTAX ERROR: Expected '(' after subroutine name in call");
        }

        // Reads the argument expressions (space separated) until the closing parenthesis
        this.args = new ArrayList<Expression>();
        while (!input.lookAhead().toString().equals(")")) {
            this.args.add(new Expression(input));
        }
        input.next(); // this consumes the clsoing parenthesis ")"

    }

    /** 
     * Executes the subroutine call. 
     * 
     * @return Statement.Status.OK after the subroutine finishes (EXIT is consumed here)
     * @throws Exception if the subroutine is not defined, or the argument count is wrong, or runtime errors occur.
     */
    @Override
    public Statement.Status execute() throws Exception {
        // Checks that the subroutine has been defined

        if (!Interpreter.MEMORY.isSubDefined(this.name)) {
            throw new Exception("RUNTIME ERROR: Subroutine '" + this.name + "' is not defined.");
        }

        // Retrieves the stored parameter names and body
        ArrayList<Token> params = Interpreter.MEMORY.getSubParams(this.name);
        Body body = Interpreter.MEMORY.getSubBody(this.name);

        // Verify that the number of arguments match the number of paramters
        if (this.args.size() != params.size()) {
            throw new Exception("RUNTIME ERROR: Subroutine '" + this.name + "' expects " + params.size() + "argument(s), but got " + this.args.size() + ".");
        }
        /**
         * Evaluate Arguments within the caller scope, befor the new scope is entered
         * Evaluates arguments in the caller's scope, before it enters a new scope.
         * This must happen before so that expressions like  fpp(x) correctly read x from from callers variables.
         */
        ArrayList<DataValue> argVals = new ArrayList<DataValue>();
        for (Expression arg : this.args) {
            argVals.add(arg.evaluate());
        }
        /**
         * Isolated Scope Creation
         * Subroutines run in a completely independent scope.
         * The isolated scope cannot see or modify any of the caller variables.
         */
        Interpreter.MEMORY.beginIsolatedScope();

        // Declares each parameter as a local variable and assigns the argument value
        for (int i = 0; i < params.size(); i++) {
            Interpreter.MEMORY.declareVariable(params.get(i));
            Interpreter.MEMORY.storeValue(params.get(i), argVals.get(i));
        }

        // Execute Body
        Statement.Status status = body.execute();

        // Tear Down Scope
        Interpreter.MEMORY.endScope();

        if (status == Statement.Status.EXIT) {
            return Statement.Status.OK;
        }
        return status; // propagates OK or BREAK
    }

    /**
     * Returns the string to representation of this call statement. 
     * 
     * @return formatted "call NAME(args)" string
     */
    @Override
    public String toString() {
        // Builds the argument list as space-seperated expressions
        String argStr = "";
        for (Expression e : this.args) {
            argStr += e + " "; 
        }
        argStr = argStr.strip(); // removes the trailing space 

        return "call " + this.name + "(" + argStr + ")";
    }
    
}
