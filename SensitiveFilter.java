package com.canteen.filter;

import java.util.Set;

import java.util.*;

public class SensitiveFilter {

    private static final Set<String> WORDS;

    static {
        WORDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
                 "屎","傻逼"
        )));
    }

    public static boolean hit(String text) {
        if (text == null) return false;
        for (String w : WORDS) {
            if (text.contains(w)) return true;
        }
        return false;
    }
}
