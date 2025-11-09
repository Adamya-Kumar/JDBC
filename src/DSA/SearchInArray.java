package DSA;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SearchInArray {
    public static void main(String[] args) {
        List<Integer> list= Arrays.asList(2,4,5,6,7,8,9,12,14,34,67);
        int key=6;
        System.out.println("Linear search: "+list.contains(key));
        StringBuilder sb=new StringBuilder("");
        sb.append("Binary Search: ");
        sb.append(Collections.binarySearch(list, key) > 0);
        System.out.println(sb);
    }
}
