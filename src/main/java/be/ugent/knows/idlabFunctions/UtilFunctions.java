package be.ugent.knows.idlabFunctions;

public class UtilFunctions {

    public static boolean equal(String str1, String str2) {
        return RMLFunctions.equals(str1, str2);
    }

    public static boolean notEqual(String str1, String str2) {
        return RMLFunctions.notEquals(str1, str2);
    }
}
