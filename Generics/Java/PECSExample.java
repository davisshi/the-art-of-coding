import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class PECSExample {

    /**
     * Copies matching elements from a producer list into a consumer list.
     *
     * @param dest   Consumer (? super T): accepts elements of type T (or subtypes of T).
     * @param src    Producer (? extends T): yields elements of type T (or subtypes of T).
     * @param filter Condition to decide which elements to copy.
     */
    public static <T> void copyMatchingElements(
            List<? super T> dest,
            List<? extends T> src,
            Predicate<? super T> filter) {

        for (T element : src) {     // Reading from Producer -> safe as T
            if (filter.test(element)) {
                dest.add(element);  // Writing to Consumer -> safe to add T
            }
        }
    }

    public static void main(String[] args) {
        // Example 1. with Number and Object
        List<Number> numbers = List.of(1, 2.5, 3L, 4.0f);
        List<Object> objects = new ArrayList<>();

        // T is inferred as Number, so we can copy from List<Number> to List<Object>
        // Copy all elements greater than 2 from numbers to objects
        copyMatchingElements(objects, numbers, n -> n.doubleValue() > 2);

        System.out.println(objects); // Output: [2.5, 3, 4.0]

        // Example 2. with Integer and Number
        List<Integer> integers = List.of(1, 2, 3, 4, 5, 6);
        List<Number> numbers2 = new ArrayList<>();

        // T is inferred as Integer:
        // - Consumer: List<? super Integer> (satisfied by List<Number>)
        // - Producer: List<? extends Integer> (satisfied by List<Integer>)
        copyMatchingElements(numbers2, integers, n -> n % 2 == 0);

        System.out.println(numbers2); // [2, 4, 6]
    }
}
