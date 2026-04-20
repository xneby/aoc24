package utils

import java.security.MessageDigest

fun md5(msg: ByteArray): ByteArray = MessageDigest.getInstance("MD5").digest(msg)