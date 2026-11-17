import java.util.*;

public class test{
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        int a  =sc.nextInt();

        int binary = 0;

        while(a>0){
            int rem = a%2;
            binary = (binary*10)+rem;
            a=a/2;
        }
    }

    public static void modifyArray(int[] arr){
        arr[0] = 20;
    }
}

// char[] myChar = myString.toCharArray();

// StringTokenizer st = new StringTokenizer(myString);
// return  st.countTockens();