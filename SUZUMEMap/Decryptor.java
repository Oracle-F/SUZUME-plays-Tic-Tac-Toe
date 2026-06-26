/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;

/**
 *
 * @author 15095
 */
public class Decryptor {

    public static int decrypt(int encrypted, int shiftBits) {
        int key = 7;


        String binary = Integer.toBinaryString(encrypted);
        int padLen = (3 - binary.length() % 3) % 3;
        String padded = "0".repeat(padLen) + binary;

        int blockCount = padded.length() / 3;
        int[] blocks = new int[blockCount];
        for (int i = 0; i < blockCount; i++) {
            blocks[i] = Integer.parseInt(padded.substring(i * 3, (i + 1) * 3), 2);
        }

        int[] keys = new int[blockCount];
        int k = 7;
        for (int i = blockCount - 1; i >= 0; i--) {
            keys[i] = k;
            k >>= shiftBits;
        }


        int[] original = new int[blockCount];
        for (int i = 0; i < blockCount; i++) {
            int sub = keys[i] % 2;
            original[i] = (blocks[i] - sub + 8) % 8;  // wrap in 3-bit range
        }


        StringBuilder bin = new StringBuilder();
        for (int val : original) {
            String s = Integer.toBinaryString(val);
            while (s.length() < 3) s = "0" + s;
            bin.append(s);
        }

        return Integer.parseInt(bin.toString(), 2);
    }

    public static boolean matchesPattern(int num) {
        String s = String.valueOf(num);
        return s.length() == 5
            && s.charAt(0) == '1'
            && s.charAt(2) == '2'
            && s.charAt(4) == '2';
    }

    public static void main(String[] args) {
        int encrypted = 17355;

        System.out.println("Decrypting 17355 with all shiftBits (1-9)...\n");

        for (int s = 1; s <= 9; s++) {
            int decrypted = decrypt(encrypted, s);
            boolean match = matchesPattern(decrypted);
            System.out.println("shiftBits=" + s + " " + decrypted
                + (match ? "  MATCHES 1?2?2!" : ""));
        }
    }
}