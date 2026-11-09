public class Encryption {

    public static String encrypt(String data, String key) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < data.length(); i++) {

            char encrypted =
                    (char) (data.charAt(i)
                    ^ key.charAt(i % key.length()));

            result.append(encrypted);
        }

        return result.toString();
    }

    public static String decrypt(String data, String key) {

        // XOR encryption is symmetric
        return encrypt(data, key);
    }
}
