package io.github.lead788.apick;

/** 폼 값 문자열 변환(숫자는 JavaScript 와 같은 모양). / String form of values, numbers printed like JavaScript. */
final class Values {
    private Values() {
    }

    static String text(Object v) {
        if (v == null) return "";
        if (v instanceof Double || v instanceof Float) {
            double d = ((Number) v).doubleValue();
            if (d == Math.rint(d) && !Double.isInfinite(d) && Math.abs(d) < 1e15) return Long.toString((long) d);
            return Double.toString(d);
        }
        return v.toString();
    }
}
