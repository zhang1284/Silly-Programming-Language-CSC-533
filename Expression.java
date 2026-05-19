import java.util.ArrayList;

/**
 * Derived class that represents an expression in the SILLY language.
 *   @author Dave Reed (edited by Hayden Zhang)
 *   @version 1/20/26
 */
public class Expression {
    private Token tok;					    // used for simple expressions (no operators)
    private Token op;                       // used for operator
    private ArrayList<Expression> exprs;	// operator expressions or list contents

    /**
     * Creates an expression from the specified TokenStream.
     *   @param input the TokenStream from which the program is read
     */
    public Expression(TokenStream input) throws Exception {
    	this.tok = input.next();
    	if (this.tok.toString().equals("(")) {
			this.exprs = new ArrayList<Expression>();
    		if (input.lookAhead().getType() == Token.Type.UNARY_OP) {
    			this.op = input.next();
    			this.exprs.add(new Expression(input));
    		} 
    		else {
    			this.exprs.add(new Expression(input));
    			if (input.lookAhead().getType() == Token.Type.BINARY_OP) {
    			    this.op = input.next();
    			    this.exprs.add(new Expression(input));
    			}
    			else {
    				throw new Exception("SYNTAX ERROR: Malformed expression");
    			}
            }
    		if (!(input.next().toString().equals(")"))) {
    		    throw new Exception("SYNTAX ERROR: Malformed expression");
    		}
        }
    	else if (this.tok.toString().equals("[")) {
			this.exprs = new ArrayList<Expression>(); 
			while (!input.lookAhead().toString().equals("]")) {
				this.exprs.add(new Expression(input));
			}
			input.next();
    	}
    	else if (this.tok.getType() != Token.Type.IDENTIFIER &&
                 this.tok.getType() != Token.Type.INT_LITERAL &&    
                 this.tok.getType() != Token.Type.STR_LITERAL &&
                 this.tok.getType() != Token.Type.BOO_LITERAL) {
          throw new Exception("SYNTAX ERROR: malformed expression");
    	}
    }

    /**
     * Evaluates the current expression.
     * 
     * Modified HW2 for resubmission:
     *   Modification of Boolean operators '&'', and, '|', (or) for Boolean operations
     *   List concatentation using '+' for LIST operations
     *   '#' unary operator for the String/List length
     *   '@' binary operator for the String/List indexing 
     * 
     * Modified this for my HW3 to have correct structure for the '@' indexing block so
     * the inter index casting only occurs when the operator is '@'.
     * Implementing these changes have successfully lead to solving of errors while the class evaluates Boolean expressions.
     *   @return the value represented by the expression
     */
    public DataValue evaluate() throws Exception {
    	if (this.op == null) {
    		if (this.tok.toString().equals("[")) {
            	ArrayList<DataValue> vals = new ArrayList<DataValue>();
            	for (Expression e : this.exprs) {
            		vals.add(e.evaluate());
            	}
            	return new ListValue(vals);
            }
    		else if (this.tok.getType() == Token.Type.IDENTIFIER) {
                if (!Interpreter.MEMORY.isDeclared(this.tok)) {
                    throw new Exception("RUNTIME ERROR: variable " + this.tok + " is undeclared");
                }
                return Interpreter.MEMORY.lookupValue(this.tok);
            } else if (this.tok.getType() == Token.Type.INT_LITERAL) {
                return new IntegerValue(Integer.parseInt(this.tok.toString()));
            } else if (this.tok.getType() == Token.Type.STR_LITERAL) {
            	String s = this.tok.toString();
                return new StringValue(s.substring(1, s.length()-1));
            } else if (this.tok.getType() == Token.Type.BOO_LITERAL) {
                return new BooleanValue(Boolean.valueOf(this.tok.toString()));
            }
        } else if (this.op.getType() == Token.Type.UNARY_OP) {
            DataValue rhs = this.exprs.get(0).evaluate();
            
            if (this.op.toString().equals("!")) {
                if (rhs.getType() == DataValue.Type.BOOLEAN) {
                    boolean b2 = ((Boolean) (rhs.getValue()));
                    return new BooleanValue(!b2);
                }
                throw new Exception("RUNTIME ERROR: ! requires BOOLEAN");
            }
            // Q3: # (length)
            else if (this.op.toString().equals("#")) {
                if (rhs.getType() == DataValue.Type.STRING) {
                    String s = (String) rhs.getValue();
                    return new IntegerValue(s.length());
                } else if (rhs.getType() == DataValue.Type.LIST) {
                    ArrayList<DataValue> list = (ArrayList<DataValue>) rhs.getValue();
                    return new IntegerValue(list.size());
                }
                throw new Exception("RUNTIME ERROR: # requires STRING or LIST");
            }
            throw new Exception("RUNTIME ERROR: Type mismatch in unary expression");
        } else if (this.op.getType() == Token.Type.BINARY_OP) {
            DataValue lhs = this.exprs.get(0).evaluate();
            DataValue rhs = this.exprs.get(1).evaluate();

            // Q3: @ (indexing)
            if (op.toString().equals("@")) {
                int index = (Integer) rhs.getValue();
                
                if (lhs.getType() == DataValue.Type.STRING) {
                String s = (String) lhs.getValue();
                if (index < 0 || index >= s.length()) {
                    throw new Exception("RUNTIME ERROR: index out of bounds");
                }
                return new StringValue(String.valueOf(s.charAt(index)));
            } else if (lhs.getType() == DataValue.Type.LIST) {
                ArrayList<DataValue> list = (ArrayList<DataValue>) lhs.getValue();
                if (index < 0 || index >= list.size()) {
                    throw new Exception("RUNTIME ERROR: index out of bounds");
                }
                return list.get(index);
                
            }
            throw new Exception("RUNTIME ERROR: @ requires STRING or LIST");
        
        }

        
        if (lhs.getType() == rhs.getType()) {
                if (op.toString().equals("=")) {
                    return new BooleanValue(lhs.compareTo(rhs) == 0);
                } else if (op.toString().equals("\\")) {
                    return new BooleanValue(lhs.compareTo(rhs) != 0);
                } else if (op.toString().equals(">")) {
                    return new BooleanValue(lhs.compareTo(rhs) > 0);
                } else if (op.toString().equals("<")) {
                    return new BooleanValue(lhs.compareTo(rhs) < 0);
                } else if (lhs.getType() == DataValue.Type.BOOLEAN) {
                    boolean b1 = (Boolean)lhs.getValue();
                    boolean b2 = (Boolean)rhs.getValue();

                    // Boolean Operators Q1
                    if (op.toString().equals("&")) {
                        return new BooleanValue(b1 && b2);
                    }
                    else if (op.toString().equals("|")) {
                        return new BooleanValue(b1 || b2);
                    }
                
                    // String 
                 } else if (lhs.getType() == DataValue.Type.STRING) {
                        String str1 = (String) lhs.getValue();
                        String str2 = (String) rhs.getValue();

                        if (op.toString().equals("+")) {
                            return new StringValue(str1 + str2);
                        }
                 
                    // List Concatenation Q2
                    } else if (lhs.getType() == DataValue.Type.LIST) {
                        if (op.toString().equals("+")) {
                            ArrayList<DataValue> list1 = (ArrayList<DataValue>) lhs.getValue();
                            ArrayList<DataValue> list2 = (ArrayList<DataValue>) rhs.getValue();

                            ArrayList<DataValue> combined = new ArrayList<DataValue>();
                            combined.addAll(list1);
                            combined.addAll(list2);

                            return new ListValue(combined);
                        }
                    }
        
               //Integers
                else if (lhs.getType() == DataValue.Type.INTEGER) {
                    int num1 = ((Integer) (lhs.getValue()));
                    int num2 = ((Integer) (rhs.getValue()));

                    if (op.toString().equals("+")) {
                        return new IntegerValue(num1 + num2);
                    } else if (op.toString().equals("*")) {
                        return new IntegerValue(num1 * num2);
                    } else if (op.toString().equals("/")) {
                        return new IntegerValue(num1 / num2);
                    } else if (op.toString().equals("%")) {
                        return new IntegerValue(num1 % num2);
                    } else if (op.toString().equals("^")) {
                        return new IntegerValue((int)Math.pow(num1, num2));
                    }
                } 
        }
            
            throw new Exception("RUNTIME ERROR: Type mismatch in binary expression");
        }
        return null;
    }

    /**
     * Converts the current expression into a String.
     *   @return the String representation of this expression
     */
    public String toString() {
        if (this.op == null) {
        	if (this.tok.toString().equals("[")) {
            	String message = "[";
            	for (Expression e: this.exprs) {
            		message += e + " ";
            	}
            	return message.trim() + "]";
            }
        	else {
        		return this.tok.toString();
        	}
        }
        else if (this.op.getType() == Token.Type.UNARY_OP){
	        return "(" + this.op + " " + this.exprs.get(0) + ")";
        }
        else {
	        return "(" + this.exprs.get(0) + " " + this.op + " " + this.exprs.get(1) + ")";
        }
    }
}




    

