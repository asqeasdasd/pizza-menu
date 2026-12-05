package ru.pizzamenu.calculator;
/** Recursive arithmetic parser with no Java evaluation or external engine. */
public final class CalculatorMath {
    private final String input;private int position;
    private CalculatorMath(String input){this.input=input;}
    public static void validate(String input){
        if(input==null||input.length()>512)throw new IllegalArgumentException("Expression");
        CalculatorMath parser=new CalculatorMath(input);parser.sum();parser.space();if(parser.position!=input.length())throw new IllegalArgumentException("Expression");
    }
    public static double evaluate(String input){
        if(input==null||input.length()>512)throw new IllegalArgumentException("Expression");
        CalculatorMath parser=new CalculatorMath(input);double result=parser.sum();parser.space();
        if(parser.position!=input.length()||!Double.isFinite(result))throw new IllegalArgumentException("Expression");return result;
    }
    public static String format(double value){return new java.math.BigDecimal(Double.toString(value)).stripTrailingZeros().toPlainString();}
    private void space(){while(position<input.length()&&Character.isWhitespace(input.charAt(position)))position++;}
    private boolean take(char c){space();if(position<input.length()&&input.charAt(position)==c){position++;return true;}return false;}
    private double sum(){double value=product();while(true){if(take('+'))value+=product();else if(take('-'))value-=product();else return value;}}
    private double product(){double value=unary();while(true){if(take('*'))value*=unary();else if(take('/'))value/=unary();else if(take('%'))value%=unary();else return value;}}
    private double unary(){if(take('+'))return unary();if(take('-'))return -unary();return power();}
    private double power(){double value=atom();if(take('^'))value=Math.pow(value,unary());return value;}
    private double stacks(double value){
        space();if(position<input.length()&&"sScC\u0441\u0421".indexOf(input.charAt(position))>=0){position++;return value*64;}
        return value;
    }
    private double atom(){
        if(take('(')){double value=sum();if(!take(')'))throw new IllegalArgumentException("Parenthesis");return stacks(value);}
        space();int start=position;
        if(position<input.length()&&Character.isLetter(input.charAt(position))){
            while(position<input.length()&&Character.isLetter(input.charAt(position)))position++;
            String function=input.substring(start,position).toLowerCase(java.util.Locale.ROOT);
            if(function.equals("pi"))return Math.PI;if(function.equals("e"))return Math.E;
            if(!take('('))throw new IllegalArgumentException("Function");double value=sum();
            if(!take(')'))throw new IllegalArgumentException("Parenthesis");
            if(function.equals("sqrt"))return Math.sqrt(value);if(function.equals("cbrt"))return Math.cbrt(value);
            if(function.equals("abs"))return Math.abs(value);if(function.equals("sin"))return Math.sin(value);if(function.equals("cos"))return Math.cos(value);if(function.equals("tan"))return Math.tan(value);
            if(function.equals("log"))return Math.log10(value);if(function.equals("ln"))return Math.log(value);if(function.equals("floor"))return Math.floor(value);if(function.equals("ceil"))return Math.ceil(value);
            throw new IllegalArgumentException("Function");
        }
        while(position<input.length()&&(Character.isDigit(input.charAt(position))||input.charAt(position)=='.'))position++;
        if(position==start)throw new IllegalArgumentException("Number");try{return stacks(Double.parseDouble(input.substring(start,position)));}catch(NumberFormatException e){throw new IllegalArgumentException("Number");}
    }
}
