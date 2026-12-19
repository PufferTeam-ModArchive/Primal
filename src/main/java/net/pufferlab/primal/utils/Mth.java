package net.pufferlab.primal.utils;

public class Mth {

    public static int floor(float value) {
        return (int) Math.floor(value);
    }

    public static int floor(double value) {
        return (int) Math.floor(value);
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    public static float clamp(float value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }

    public static int pow2(int value) {
        return (value * value);
    }

    public static double pow2(double value) {
        return (value * value);
    }

    public static float pow(float value, float exp) {
        return (float) Math.pow(value, exp);
    }

    public static float pow(float value, int exp) {
        return Mth.fastpow(value, exp);
    }

    public static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }

    public static float fastpow(float base, int exp) {
        float result = 1.0F;

        if (exp < 0) {
            base = 1.0F / base;
            exp = -exp;
        }

        while (exp > 0) {
            if ((exp & 1) != 0) {
                result *= base;
            }

            base *= base;
            exp >>= 1;
        }

        return result;
    }

    public static float smoothstep(float x, float edge0, float edge1) {
        x = Math.max(0.0F, Math.min(1.0F, (x - edge0) / (edge1 - edge0)));
        return x * x * (3.0F - 2.0F * x);
    }

    public static long binomCoefficient(long n, long k) {
        if (k < 0 || k > n) return 0;

        if (k > n - k) k = n - k;

        long c = 1;

        for (long i = 1; i <= k; i++) {
            c *= n--;
            c /= i;
        }

        return c;
    }

    public static float interpolate(float x, float x0, float y0, float x1, float y1) {
        return ((y0 * (x1 - x)) + (y1 * (x - x0))) / (x1 - x0);
    }

    public static float normalize(float v) {
        return (v + 1.0F) / 2.0F;
    }

    public static boolean isInArea(int selX, int selY, int areaX, int areaY, int areaWidth, int areaHeight) {
        return selX >= areaX && selX < areaX + areaWidth && selY >= areaY && selY < areaY + areaHeight;
    }

    public static boolean isInArea(int selX, int selY, double areaX, double areaY, int areaWidth, int areaHeight) {
        return selX >= areaX && selX < areaX + areaWidth && selY >= areaY && selY < areaY + areaHeight;
    }

    public static int toInt(long value) {
        int valueInt = (int) value;
        if (valueInt != value) {
            return Integer.MAX_VALUE;
        }
        return valueInt;
    }

    public static byte toByte(int value) {
        byte valueByte = (byte) value;
        if (valueByte != value) {
            return Byte.MAX_VALUE;
        }
        return valueByte;
    }

    public static int parseInt(String number) {
        try {
            return Integer.parseInt(number);
        } catch (Exception e) {
            return 0;
        }
    }

    public static boolean isInRange(int number, int range, int number2) {
        int max = Math.abs(number) + range;
        int min = Math.abs(number) - range;
        if (number2 <= max && number2 >= min) {
            return true;
        }
        return false;
    }

    public static boolean roughlyEquals(float number, float number2) {
        return roughlyEquals(number, number2, 0.0001D);
    }

    public static boolean roughlyEquals(double number, double number2) {
        return roughlyEquals(number, number2, 0.0001D);
    }

    public static boolean roughlyEquals(float a, float b, float range) {
        return Math.abs(a - b) <= range;
    }

    public static boolean roughlyEquals(double a, double b, double range) {
        return Math.abs(a - b) <= range;
    }
}
