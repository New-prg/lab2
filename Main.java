import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class Main {

    // Поддержка: + - * / ^, скобки (), унарные +/-, переменные a_z0_9_, функции: sin, cos, tan, sqrt, abs, log, ln, min, max, pow.
    // Переменные спрашиваются у пользователя один раз при первом упоминании.

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Evaluator eval = new Evaluator(in);

        String defaultExpr = "2*x + 3*(y - 5) + sin(1) + max(4, z) - pow(2, 3)";

        System.out.println("Enter the expression (or empty for test):");
        String line = in.nextLine().trim();
        if (line.isEmpty()) {
            line = defaultExpr;
            System.out.println("Test expression: " + line);
        }

        try {
            double result = eval.evaluate(line);
            System.out.println("Result: " + result);
        } catch (RuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    static class Evaluator {
        private final Scanner in;
        private final Map<String, Double> vars = new HashMap<>();

        private String s;
        private int pos;
        private int ch;

        Evaluator(Scanner in) {
            this.in = in;
        }

        double evaluate(String input) {
            this.s = input;
            this.pos = -1;
            nextChar();
            double x = parseExpression();
            skipSpaces();
            if (ch != -1) {
                throw error("wrong symbols at the end");
            }
            return x;
        }

        private double parseExpression() {
            double x = parseTerm();
            for (;;) {
                skipSpaces();
                if (eat('+')) {
                    x = x + parseTerm();
                } else if (eat('-')) {
                    x = x - parseTerm();
                } else {
                    return x;
                }
            }
        }

        private double parseTerm() {
            double x = parseFactor();
            for (;;) {
                skipSpaces();
                if (eat('*')) {
                    x = x * parseFactor();
                } else if (eat('/')) {
                    double y = parseFactor();
                    if (y == 0.0) throw error("division by zero");
                    x = x / y;
                } else {
                    return x;
                }
            }
        }

        private double parseFactor() {
            skipSpaces();

           
            if (eat('+')) return +parseFactor();
            if (eat('-')) return -parseFactor();

            double x;
            int start = this.pos;

            if (eat('(')) {
                x = parseExpression();
                if (!eat(')')) throw error("expected ')'");
            } else if (isDigit(ch) || ch == '.') {
               
                while (isDigit(ch) || ch == '.') nextChar();
                String num = s.substring(start, this.pos).trim();
                try {
                    x = Double.parseDouble(num);
                } catch (NumberFormatException nfe) {
                    throw error("wrong number: " + num);
                }
            } else if (isIdentStart(ch)) {
             
                while (isIdentPart(ch)) nextChar();
                String name = s.substring(start, this.pos);

                skipSpaces();
                if (eat('(')) {
                  
                    List<Double> args = new ArrayList<>();
                    skipSpaces();
                    if (!eat(')')) {
                        do {
                            args.add(parseExpression());
                            skipSpaces();
                        } while (eat(','));
                        if (!eat(')')) throw error("expected ')' after function arguments");
                    }
                    x = callFunction(name, args);
                } else {
               
                    x = getVar(name);
                }
            } else {
                throw error("unexpected symbol: " + showChar(ch));
            }

        
            skipSpaces();
            if (eat('^')) {
                double y = parseFactor();
                x = Math.pow(x, y);
            }

            return x;
        }

        
        private void nextChar() {
            pos++;
            ch = (pos < s.length()) ? s.charAt(pos) : -1;
        }

        private boolean eat(int c) {
            skipSpaces();
            if (ch == c) {
                nextChar();
                return true;
            }
            return false;
        }

        private void skipSpaces() {
            while (ch != -1 && Character.isWhitespace(ch)) nextChar();
        }

        private boolean isDigit(int c) {
            return c >= '0' && c <= '9';
        }

        private boolean isIdentStart(int c) {
            return Character.isLetter(c) || c == '_';
        }

        private boolean isIdentPart(int c) {
            return Character.isLetterOrDigit(c) || c == '_';
        }

        private String showChar(int c) {
            if (c == -1) return "<EOF>";
            return "'" + (char)c + "'";
        }

        private RuntimeException error(String msg) {
            return new RuntimeException(msg + " (position " + Math.max(0, pos) + ")");
        }

        private double getVar(String name) {
            Double v = vars.get(name);
            if (v == null) {
                System.out.print("enter value for " + name + ": ");
                v = readDouble();
                vars.put(name, v);
            }
            return v;
        }

        private double readDouble() {
            while (true) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.print("enter number: ");
                    continue;
                }
                
                line = line.replace(',', '.');
                try {
                    return Double.parseDouble(line);
                } catch (NumberFormatException e) {
                    System.out.print("wrong number, try again: ");
                }
            }
        }

        private double callFunction(String name, List<Double> args) {
            String f = name.toLowerCase();

        
            if (f.equals("sin"))  { checkArity(f, args, 1); return Math.sin(args.get(0)); }
            if (f.equals("cos"))  { checkArity(f, args, 1); return Math.cos(args.get(0)); }
            if (f.equals("tan"))  { checkArity(f, args, 1); return Math.tan(args.get(0)); }
            if (f.equals("sqrt")) { checkArity(f, args, 1); 
                                     double a = args.get(0);
                                     if (a < 0) throw error("sqrt of negative number");
                                     return Math.sqrt(a); }
            if (f.equals("abs"))  { checkArity(f, args, 1); return Math.abs(args.get(0)); }
            if (f.equals("log") || f.equals("ln")) { 
                checkArity(f, args, 1); 
                double a = args.get(0);
                if (a <= 0) throw error("log argument <= 0");
                return Math.log(a); 
            }

    
            if (f.equals("min"))  { checkArity(f, args, 2); return Math.min(args.get(0), args.get(1)); }
            if (f.equals("max"))  { checkArity(f, args, 2); return Math.max(args.get(0), args.get(1)); }
            if (f.equals("pow"))  { checkArity(f, args, 2); return Math.pow(args.get(0), args.get(1)); }

            throw error("unknown function: " + name);
        }

        private void checkArity(String name, List<Double> args, int n) {
            if (args.size() != n) {
                throw error("function " + name + " expects " + n + " arguments");
            }
        }
    }

}
