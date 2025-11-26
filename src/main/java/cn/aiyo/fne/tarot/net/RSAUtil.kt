package cn.aiyo.fne.tarot.net

import android.util.Log
import java.io.ByteArrayOutputStream
import java.security.*
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.InvalidKeySpecException
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.*
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.IllegalBlockSizeException
import javax.crypto.NoSuchPaddingException

/**
 */
object RSAUtil {
    /**
     * 加密算法RSA
     * /RSA/ECB/PKCS1Padding  RSA
     */
    const val KEY_ALGORITHM = "RSA/ECB/PKCS1Padding"

    /**
     * 签名算法
     */
    const val SIGNATURE_ALGORITHM = "MD5withRSA"

    /**
     * 获取公钥的key
     */
    const val PUBLIC_KEY =
        "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQC148k4rCYKjcDmIOyen0Ik7+fNrNsYd7CVPehWcxobXjSKuMo0wFbTjRU06mjFQxTga8uzwvleGrnQCdvi1vOnnNucTHa52FWF9zbEoETaLZP2o8Au7qFhjU8iGs4Df8rRl4yyIup9mjNK7s9ngr/iPZd2XWEPA3J6cin4IPBW/QIDAQAB"

    //  const val NEW_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAr4NW5zC4Cz+f28ZfrfCvn9fCBysUdmVAmcBlc8Ozfcu1+aoeOy7rDHF3gM6v4MEdtH9cK4Ku0rKWDzJGGB0MdrMtz2Lf8vi/BihqzBW1OXIiHCsZrQw9O194thS7YXYZmWNyZpxAqHWfbPbutHhhOmrYuDbVpSNbgb6dq/MZa/4RDny8ddXPs9szLFNw3OsrEcsmZa1T/6NJCY1blGY6ERR6Fojd1ffUBJ7XxHpv8DFJyvceiEQgH/aJW5v0O1fqxDo3Ok3btOLZPfkhT+BI+b4NuuztFMqqYuXKT3rkqdXY3t/ZqW7JGy1RcdD244SXx"
    const val NEW_PUBLIC_KEY =
        "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAr4NW5zC4Cz+f28ZfrfCvn9fCBysUdmVAmcBlc8Ozfcu1+aoeOy7rDHF3gM6v4MEdtH9cK4Ku0rKWDzJGGB0MdrMtz2Lf8vi/BihqzBW1OXIiHCsZrQw9O194thS7YXYZmWNyZpxAqHWfbPbutHhhOmrYuDbVpSNbgb6dq/MZa/4RDny8ddXPs9szLFNw3OsrEcsmZa1T/6NJCY1blGY6ERR6Fojd1ffUBJ7XxHpv8DFJyvceiEQgH/aJW5v0O1fqxDo3Ok3btOLZPfkhT+BI+b4NuuztFMqqYuXKT3rkqdXY3t/ZqW7JGy1RcdD244SXxRNxof7KUYauD4LmAJReQQIDAQAB"

    /**
     * 获取私钥的key
     */
    const val PRIVATE_KEY =
        "MJn85nS46+AyERHDWbnDrcBQJ4btaYG4cqaSD/AN5zD3zlBwJAIM8hfO6648sTrZR7lzItj0xC1G+xgQv1PX+wZlyZIHUwyp0sfgfvICw+SKIHAHICE+ed1wiv5zFObD8491xW1wJBAJq+gqJSKfEARGjxtUGye7xPGEIQa4ICjrlT58x6UiM1Nxi93tHdvyl82Rs6FhDDus0ipLfu5HrPFQp5wWm1IFk="
    const val NEW_PRIVATE_KEY =
        "MIIEpAIBAAKCAQEAr4NW5zC4Cz+f28ZfrfCvn9fCBysUdmVAmcBlc8Ozfcu1+aoeOy7rDHF3gM6v4MEdtH9cK4Ku0rKWDzJGGB0MdrMtz2Lf8vi/BihqzBW1OXIiHCsZrQw9O194thS7YXYZmWNyZpxAqHWfbPbutHhhOmrYuDbVpSNbgb6dq/MZa/4RDny8ddXPs9szLFNw3OsrEcsmZa1T/6NJCY1blGY6ERR6Fojd1ffUBJ7XxHpv8DFJyvceiEQgH/aJW5v0O1fqxDo3Ok3btOLZPfkhT+BI+b4NuuztFMqqYuXKT3rkqdXY3t/ZqW7JGy1RcdD244SXxRNxof7KUYauD4LmAJReQQIDAQABAoIBAFeStP3N9UbHjD/gj0T+3uJmiU2CVUdt5fnRYc2NTDXsOvRDyanGE0m2I+aFOoRuVyAEnDypjAldSjpy3z6Q3/MqHCVqNEvLiaTM7dy+yBnNtO9RIhKSFMtXK6fOWGCcyNEcKazBMhHb/pwj6Z7qobjALzpbQeaP6cynC40MUxbqbi3MmaEEJ6TRbm4QCNeehO8hFWbKFQGRfl32TTG++c5OtxdjJ6UtsZOzYWPGMEleKY5SeX2EKLZ/IvYuPGT48hRV5RiI8BBDnopcGhWyGHFP9FgFlp4COYmYzcbbZN/TxwHRMG2QeUFgCyurjb2tLLYgihbOOdKYP7HXMS+nh0ECgYEA4bQQXSi2/nOdaI6QihJne1mQk1m6/kKOaHaUzBZnzJiFcqhiwbujFMLbETpIzC/L5J0R6ekBOMr1J5t0GVCpSTV/q8yjf01aRtUeoJANKX3z6yW70Cgvxu+qNBCcam+5qlcngZzv/BZ869Iuuek3d91T3Bq5RT79ls3M7fsXzGUCgYEAxxKQo7Y7FvNSx0T+0M+HoLT0zOrx1eHbai0pIvxBKdINh9Yo34F43O69wSkG3OelWU6eh3NIPbWU/UAhcly4iLb3+TMfMUY3gbwJaMd+1m4qGkDQbEeRh2KuHFbI10UYtwUKhzgMInZiMv1OjbK5RJSg7M7y9/XtwCdCJG9jZq0CgYEAh07ElKTI98hl8H2vRyb7ZKZwFvYvNSi/aP7V+3ffKHezYOZztgMAJH0gibZwWAC7ckV7rMgkFGEQEXuPYXHK2vm4nUzkI3hDC73OS6GwUlSQ+0K20naVFeUuG2Jt8x0hqG3xYDGuaWkt4M4zdv7KYxCLqqNWuJ2nt1WPaogiX0UCgYA+9BMDgpxbHKWf2KTQeeCFJNSJfP7vSVZu1Es/AhDFXeTjgQk57SLAk0s0q3m9IBA9FsyxPvaodSThlYc+OC4vJdVzXARQO8lP4JwFI5lrzDjKRpbitxtBeiZfVd57nSE8t35l1oaX22Igh9RwoQVPt8TQPn29hmsiKggTp5oCnQKBgQDBUtdlyN0vUBB/ibW7wnxUjEIWEcpMPMvAzL2k864HtMwGj2aicKm5c/TdVKBPMhrlD5Oxvls9rAeK+ZTwLVfFM6j4lGaoIiFXoypICNPTqurZHYPuLCw54UC3+AucswAVxoY0c85rKOywv0wOyIJRcupmSxke7rrgNd1I0/ts/g=="

    /**
     *  RSA最大解密密文大小，2048位的公钥，2048/8=256
     * RSA最大加密明文大小
     */
    private const val MAX_ENCRYPT_BLOCK = 117

    /**
     * RSA最大加密明文大小，2048位的公钥，2048/8-11=245
     * RSA最大解密密文大小
     */
    private const val MAX_DECRYPT_BLOCK = 128

    /**
     * 私钥
     */
    var PRIVATE_KEY_RSA: RSAPrivateKey? = null

    /**
     * 公钥
     */
    var PUBLIC_KEY_RSA: RSAPublicKey? = null

    /**
     * 生成密钥对(公钥和私钥)
     */
    @Throws(Exception::class)
    fun genKeyPair(): Map<String, Any> {
        val keyPairGen = KeyPairGenerator.getInstance(KEY_ALGORITHM)
        keyPairGen.initialize(1024)
        val keyPair = keyPairGen.generateKeyPair()
        val publicKey = keyPair.public as RSAPublicKey
        val privateKey = keyPair.private as RSAPrivateKey
        val keyMap: MutableMap<String, Any> = HashMap(2)
        keyMap[PUBLIC_KEY] = publicKey
        keyMap[PRIVATE_KEY] = privateKey
        return keyMap
    }

    /**
     * 私钥解密(分段)
     *
     * @param encryptedData 已加密数据
     */
    @Throws(Exception::class)
    fun decryptByPrivateKey(encryptedData: ByteArray?): ByteArray? {
        if (PRIVATE_KEY_RSA == null) {
            throw Exception("解密私钥为空，请设置")
        }
        var cipher: Cipher? = null
        return try {
            cipher = Cipher.getInstance(KEY_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, PRIVATE_KEY_RSA)
            val inputLen = encryptedData!!.size
            val out = ByteArrayOutputStream()
            var offSet = 0
            var cache: ByteArray? = null
            var i = 0
            // 对数据分段解密
            while (inputLen - offSet > 0) {
                cache = if (inputLen - offSet > MAX_DECRYPT_BLOCK) {
                    cipher.doFinal(encryptedData, offSet, MAX_DECRYPT_BLOCK)
                } else {
                    cipher.doFinal(encryptedData, offSet, inputLen - offSet)
                }
                out.write(cache, 0, cache.size)
                i++
                offSet = i * MAX_DECRYPT_BLOCK
            }
            // cache = cipher.doFinal(encryptedData)
            //out.write(cache, 0, cache!!.size)
            val decryptedData = out.toByteArray()
            out.close()
            decryptedData
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此解密算法")
        } catch (e: NoSuchPaddingException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeyException) {
            throw Exception("解密私钥非法,请检查")
        } catch (e: IllegalBlockSizeException) {
            throw Exception("密文长度非法")
        } catch (e: BadPaddingException) {
            throw Exception("密文数据已损坏==")
        }
    }

    /**
     * 私钥解密(不分段)
     *
     * @param encryptedData 已加密数据
     */
    @Throws(Exception::class)
    fun decryptByPrivateKeyNo(privateKey: String, encryptedData: ByteArray?): ByteArray? {
        loadPrivateKey(privateKey)
        if (PRIVATE_KEY_RSA == null) {
            throw Exception("解密私钥为空，请设置")
        }
        var cipher: Cipher? = null
        return try {
            cipher = Cipher.getInstance(KEY_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, PRIVATE_KEY_RSA)
            var cache: ByteArray
            cache = cipher.doFinal(encryptedData)
            cache
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此解密算法")
        } catch (e: NoSuchPaddingException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeyException) {
            throw Exception("解密私钥非法,请检查")
        } catch (e: IllegalBlockSizeException) {
            throw Exception("密文长度非法")
        } catch (e: BadPaddingException) {
            throw Exception("密文数据已损坏==")
        }
    }


    /**
     * 公钥解密(分段)
     */
    @Throws(Exception::class)
    fun decryptByPublicKey(encryptedData: ByteArray?): ByteArray? {
        if (PUBLIC_KEY_RSA == null) {
            throw Exception("解密公钥为空，请设置")
        }
        var cipher: Cipher? = null
        return try {
            cipher = Cipher.getInstance(KEY_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, PUBLIC_KEY_RSA)
            val inputLen = encryptedData!!.size
            val out = ByteArrayOutputStream()
            var offSet = 0
            var cache: ByteArray
            var i = 0
            // 对数据分段解密
            while (inputLen - offSet > 0) {
                cache = if (inputLen - offSet > MAX_DECRYPT_BLOCK) {
                    cipher.doFinal(encryptedData, offSet, MAX_DECRYPT_BLOCK)
                } else {
                    cipher.doFinal(encryptedData, offSet, inputLen - offSet)
                }
                out.write(cache, 0, cache.size)
                i++
                offSet = i * MAX_DECRYPT_BLOCK
            }
            val decryptedData = out.toByteArray()
            out.close()
            decryptedData
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此解密算法")
        } catch (e: NoSuchPaddingException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeyException) {
            throw Exception("解密公钥非法,请检查")
        } catch (e: IllegalBlockSizeException) {
            throw Exception("密文长度非法")
        } catch (e: BadPaddingException) {
            throw Exception("密文数据已损坏")
        }
    }


    /**
     * 公钥加密（分段）
     *
     * @param data 源数据
     */
    @Throws(Exception::class)
    fun encryptByPublicKey(data: ByteArray): ByteArray? {
        Log.e("公钥加密", "分段")
        if (PUBLIC_KEY_RSA == null) {
            throw Exception("加密公钥为空，请设置")
        }
        var cipher: Cipher? = null
        return try {
            cipher = Cipher.getInstance(KEY_ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, PUBLIC_KEY_RSA)

            //        byte[] encryptedData = cipher.doFinal(data);
            val inputLen = data.size
            val out = ByteArrayOutputStream()
            var offSet = 0
            var cache: ByteArray
            var i = 0
            // 对数据分段加密
            while (inputLen - offSet > 0) {
                cache = if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
                    cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK)
                } else {
                    cipher.doFinal(data, offSet, inputLen - offSet)
                }
                out.write(cache, 0, cache.size)
                i++
                offSet = i * MAX_ENCRYPT_BLOCK
            }
            val encryptedData = out.toByteArray()
            out.close()
            encryptedData
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此加密算法")
        } catch (e: NoSuchPaddingException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeyException) {
            throw Exception("加密公钥非法,请检查")
        } catch (e: IllegalBlockSizeException) {
            throw Exception("明文长度非法")
        } catch (e: BadPaddingException) {
            throw Exception("明文数据已损坏")
        }
    }


    /**
     * 公钥加密(不分段)
     *
     * @param data 源数据
     */
    @Throws(Exception::class)
    fun encryptByPublicKeyNOFD(data: ByteArray): ByteArray? {
        Log.e("公钥加密", "不分段")
        loadPublicKey(NEW_PUBLIC_KEY)
        if (PUBLIC_KEY_RSA == null) {
            throw Exception("加密公钥为空，请设置")
        }
        var cipher: Cipher? = null
        return try {
            cipher = Cipher.getInstance(KEY_ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, PUBLIC_KEY_RSA)

            //        byte[] encryptedData = cipher.doFinal(data);

            var cache: ByteArray
            cache = cipher.doFinal(data)
            cache
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此加密算法")
        } catch (e: NoSuchPaddingException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeyException) {
            throw Exception("加密公钥非法,请检查")
        } catch (e: IllegalBlockSizeException) {
            throw Exception("明文长度非法")
        } catch (e: BadPaddingException) {
            throw Exception("明文数据已损坏")
        }
    }


    /**
     * 私钥加密
     *
     * @param data 源数据
     */
    @Throws(Exception::class)
    fun encryptByPrivateKey(data: ByteArray): ByteArray? {
        if (PRIVATE_KEY_RSA == null) {
            throw Exception("加密私钥为空，请设置")
        }
        var cipher: Cipher? = null
        return try {
            cipher = Cipher.getInstance(KEY_ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, PRIVATE_KEY_RSA)
            val inputLen = data.size
            val out = ByteArrayOutputStream()
            var offSet = 0
            var cache: ByteArray
            var i = 0
            // 对数据分段加密
            while (inputLen - offSet > 0) {
                cache = if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
                    cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK)
                } else {
                    cipher.doFinal(data, offSet, inputLen - offSet)
                }
                out.write(cache, 0, cache.size)
                i++
                offSet = i * MAX_ENCRYPT_BLOCK
            }
            val encryptedData = out.toByteArray()
            out.close()
            encryptedData
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此加密算法")
        } catch (e: NoSuchPaddingException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeyException) {
            throw Exception("加密私钥非法,请检查")
        } catch (e: IllegalBlockSizeException) {
            throw Exception("明文长度非法")
        } catch (e: BadPaddingException) {
            throw Exception("明文数据已损坏")
        }
    }



    /**
     * 从字符串中加载公钥
     *
     * @param publicKeyStr 公钥数据字符串
     * @throws Exception 加载公钥时产生的异常
     */
    @Throws(Exception::class)
    fun loadPublicKey(publicKeyStr: String?) {
        PUBLIC_KEY_RSA = try {
            val buffer = Base64Util.decode(publicKeyStr)
            val keyFactory = KeyFactory.getInstance("RSA")
            val keySpec = X509EncodedKeySpec(buffer)
            keyFactory.generatePublic(keySpec) as RSAPublicKey
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此算法")
        } catch (e: InvalidKeySpecException) {
            throw Exception("公钥非法")
        } catch (e: NullPointerException) {
            throw Exception("公钥数据为空")
        } catch (e: Exception) {
            throw Exception("所有---" + e.localizedMessage + e.toString())
        }

        //Log.e("公钥","${PUBLIC_KEY_RSA}")
    }

    /**
     * 从字符串中加载私钥
     *
     * @throws Exception 加载私钥时产生的异常
     */
    @Throws(Exception::class)
    fun loadPrivateKey(privateKeyStr: String?) {
        PRIVATE_KEY_RSA = try {
            val buffer = Base64Util.decode(privateKeyStr)
            val keySpec = PKCS8EncodedKeySpec(buffer)
            val keyFactory = KeyFactory.getInstance("RSA")
            keyFactory.generatePrivate(keySpec) as RSAPrivateKey
        } catch (e: NoSuchAlgorithmException) {
            throw Exception("无此算法")
        } catch (e: InvalidKeySpecException) {
            e.printStackTrace()
            throw Exception("私钥非法")
        } catch (e: NullPointerException) {
            throw Exception("私钥数据为空")
        } catch (e: Exception) {
            throw Exception("所有-----" + e.localizedMessage)
        }
    }

    /**
     * 私钥解密后的字符串
     */
    @Throws(Exception::class)
    fun decryptPrivateWithBase64(base64String: String?): String {
        loadPrivateKey(PRIVATE_KEY)
        val binaryData = decryptByPrivateKey(Base64Util.decode(base64String))
        return String(binaryData!!)
    }
    /**
     * 私钥解密后的字符串
     */
    @Throws(Exception::class)
    fun decryptNewPrivateWithBase64(base64String: String?): String {
        loadPrivateKey(NEW_PRIVATE_KEY)
        val binaryData = decryptByPrivateKey(Base64Util.decode(base64String))
        return String(binaryData!!)
    }


    /**
     * 新私钥解密后的字符串
     */
    @Throws(Exception::class)
    fun newdecryptPrivateWithBase64(base64String: String?): String {
        loadPrivateKey(NEW_PRIVATE_KEY)
        val binaryData = decryptByPrivateKey(Base64Util.decode(base64String))
        return String(binaryData!!)
    }

    /**
     * 公钥加密后的字符串
     */
    @Throws(Exception::class)
    fun encryptPublicWithBase64(string: String): String? {
        //获取公钥
        loadPublicKey(PUBLIC_KEY)
        //字符串进行加密
        val binaryData = encryptByPublicKey(string.toByteArray())
        //结果进行base64转换
        return Base64Util.encode(binaryData)
    }


    /**
     * 新公钥加密后的字符串
     */
    fun encryptNewPublicWithBase64(string: String): String? {
        val buffer = Base64Util.decode(NEW_PUBLIC_KEY)
        val keyFactory = KeyFactory.getInstance("RSA")
        val keySpec = X509EncodedKeySpec(buffer)
        var publicKeyRsa = keyFactory.generatePublic(keySpec) as RSAPublicKey

        var cipher: Cipher? = null
        //字符串进行加密
        var data = string.toByteArray()
        cipher = Cipher.getInstance(KEY_ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, publicKeyRsa)

        val inputLen = data.size
        val out = ByteArrayOutputStream()
        var offSet = 0
        var cache: ByteArray
        var i = 0
        // 对数据分段加密
        while (inputLen - offSet > 0) {
            cache = if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
                cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK)
            } else {
                cipher.doFinal(data, offSet, inputLen - offSet)
            }
            out.write(cache, 0, cache.size)
            i++
            offSet = i * MAX_ENCRYPT_BLOCK
        }
        val encryptedData = out.toByteArray()
        out.close()
        return Base64Util.encode(encryptedData)
    }

    /**
     * 公钥解密后的字符串
     */
    @Throws(Exception::class)
    fun decryptPublicWithBase64(base64String: String?): String {
        loadPublicKey(PUBLIC_KEY)
        val binaryData = decryptByPublicKey(Base64Util.decode(base64String))
        return String(binaryData!!)
    }
    /**
     * 公钥解密后的字符串
     */
    @Throws(Exception::class)
    fun decryptNewPublicWithBase64(base64String: String?): String {
        loadPublicKey(NEW_PUBLIC_KEY)
        val binaryData = decryptByPublicKey(Base64Util.decode(base64String))
        return String(binaryData!!)
    }


    /**
     * 私钥加密后的字符串
     */
    @Throws(Exception::class)
    fun encryptPrivateWithBase64(string: String): String? {
        loadPrivateKey(PRIVATE_KEY)
        val binaryData = encryptByPrivateKey(string.toByteArray())
        return Base64Util.encode(binaryData)
    }

    @Throws(Exception::class)
    @JvmStatic
    fun main(args: Array<String>) {
        val v = """{
	"appChannel": "",
	"appVersion": "1.0.0",
	"deviceId": "unknown",
	"deviceType": "PCT-AL10",
	"imeiOrIdfa": "",
	"ipAddress": "",
	"macAddress": "A8:E5:44:36:80:CA",
	"manufacturer": "HUAWEI",
	"network": 1,
	"platform": "Android",
	"sysVersion": "10"
}"""
        val str1 = encryptPublicWithBase64(v)
        println(str1)
        val str2 = (str1)
        println(str2)
    }
}