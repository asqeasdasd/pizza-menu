package ru.pizzamenu.calculator;

import ru.pizzamenu.Text;

import java.math.BigInteger;
import java.util.regex.*;
/** Text operations used by the calculator; arbitrary precision for stack conversion. */
public final class CalculatorValues {
    private static final Pattern STACKS=Pattern.compile("(\\d+)[sScC\u0441\u0421](?:\\+(\\d+))?");
    public static boolean hasStacks(String source){return Pattern.compile("[0-9)]\\s*[sScC\u0441\u0421](?![A-Za-z])").matcher(source).find();}
    public static String result(String source,double value){
        if(!hasStacks(source))return CalculatorMath.format(value);
        java.math.BigDecimal number=new java.math.BigDecimal(CalculatorMath.format(value));
        java.math.BigDecimal[] parts=number.abs().divideAndRemainder(java.math.BigDecimal.valueOf(64));
        String text=parts[0].toBigInteger().toString()+"\u0441"+(parts[1].signum()==0?"":"+"+parts[1].stripTrailingZeros().toPlainString());
        return number.signum()<0?"-("+text+")":text;
    }
    public static String convertStacks(String source){
        String text=source.replace(" ","");
        if(text.matches("[+-]?\\d+")){
            BigInteger value=new BigInteger(text),abs=value.abs();BigInteger[] parts=abs.divideAndRemainder(BigInteger.valueOf(64));
            String result=parts[0]+"\u0441"+(parts[1].signum()==0?"":"+"+parts[1]);
            return value.signum()<0?"-("+result+")":result;
        }
        boolean negative=false;
        if(text.startsWith("-(")&&text.endsWith(")")){negative=true;text=text.substring(2,text.length()-1);}
        else if(text.startsWith("-")){negative=true;text=text.substring(1);}else if(text.startsWith("+"))text=text.substring(1);
        Matcher match=STACKS.matcher(text);if(!match.matches()){
            double value=CalculatorMath.evaluate(source);BigInteger integer;
            try{integer=new java.math.BigDecimal(CalculatorMath.format(value)).toBigIntegerExact();}catch(ArithmeticException e){throw new IllegalArgumentException("Stacks");}
            boolean stackExpression=hasStacks(source);
            return stackExpression?integer.toString():convertStacks(integer.toString());
        }
        BigInteger result=new BigInteger(match.group(1)).multiply(BigInteger.valueOf(64));
        if(match.group(2)!=null)result=result.add(new BigInteger(match.group(2)));
        return (negative?result.negate():result).toString();
    }
    public static String negate(String source){
        String value=source.trim();if(value.isEmpty())return "-";
        if(value.matches("-?[0-9]+(?:\\.[0-9]*)?"))return value.startsWith("-")?value.substring(1):"-"+value;
        if(value.startsWith("-(")&&value.endsWith(")")){
            int depth=0;boolean outer=true;
            for(int i=1;i<value.length()-1;i++){char c=value.charAt(i);if(c=='(')depth++;else if(c==')')depth--;if(depth==0){outer=false;break;}}
            if(outer)return value.substring(2,value.length()-1);
        }
        return "-("+value+")";
    }
}
