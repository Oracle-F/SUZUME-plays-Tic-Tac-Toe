/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.suzumemap;

/**
 * Decryptor - 解密器
 * 
 * 作用：解密题目中给出的加密数字 17355
 * 
 * 加密过程回顾：
 *   1. 密钥 key = 7
 *   2. 将数字转为二进制
 *   3. 从右向左每3位分一组
 *   4. 每组加上 (key % 2)，然后 key 右移 shiftBits 位
 *   5. 重新拼接成二进制，转回十进制
 * 
 * 解密就是加密的逆过程
 */

public class Decryptor {

    public static int decrypt(int encrypted, int shiftBits) {
        int key = 7;


        String binary = Integer.toBinaryString(encrypted);                      // 将加密数字转成二进制字符串
        int padLen = (3 - binary.length() % 3) % 3;                             // 补齐到3的倍数
        String padded = "0".repeat(padLen) + binary;

        int blockCount = padded.length() / 3;                                   // 将二进制字符串按3位一组分割,每组转成十进制数字
        int[] blocks = new int[blockCount];
        for (int i = 0; i < blockCount; i++) {
            blocks[i] = Integer.parseInt(padded.substring(i * 3, (i + 1) * 3), 2);
        }

        int[] keys = new int[blockCount];                                       // 第4步：生成加密时使用的密钥序列,加密时，从右向左每个 block 使用不同的 key
        // 
        int k = 7;
        for (int i = blockCount - 1; i >= 0; i--) {
            keys[i] = k;
            k >>= shiftBits;                                                    // key 右移 shiftBits 位
        }


        int[] original = new int[blockCount];                                   // 反向解密每个 block
        for (int i = 0; i < blockCount; i++) {
            int sub = keys[i] % 2;
            original[i] = (blocks[i] - sub + 8) % 8;  
        }


        StringBuilder bin = new StringBuilder();                                // 将解密后的 blocks 重新拼接成二进制
        for (int val : original) {
            String s = Integer.toBinaryString(val);
            while (s.length() < 3) s = "0" + s;
            bin.append(s);
        }

        return Integer.parseInt(bin.toString(), 2);                             // 转回十进制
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