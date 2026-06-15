/*
 * Copyright (C) 2018 Square, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package okio

import okio.internal.HashFunction
import okio.internal.Hmac
import okio.internal.Md5
import okio.internal.Sha1
import okio.internal.Sha256
import okio.internal.Sha512
import okio.internal.commonBase64
import okio.internal.commonBase64Url
import okio.internal.commonCompareTo
import okio.internal.commonCopyInto
import okio.internal.commonDecodeBase64
import okio.internal.commonDecodeHex
import okio.internal.commonEncodeUtf8
import okio.internal.commonEndsWith
import okio.internal.commonEquals
import okio.internal.commonGetByte
import okio.internal.commonGetSize
import okio.internal.commonHashCode
import okio.internal.commonHex
import okio.internal.commonIndexOf
import okio.internal.commonInternalArray
import okio.internal.commonLastIndexOf
import okio.internal.commonOf
import okio.internal.commonRangeEquals
import okio.internal.commonStartsWith
import okio.internal.commonSubstring
import okio.internal.commonToAsciiLowercase
import okio.internal.commonToAsciiUppercase
import okio.internal.commonToByteArray
import okio.internal.commonToByteString
import okio.internal.commonToString
import okio.internal.commonUtf8
import okio.internal.commonWrite

open class ByteString
internal constructor(
  internal val data: ByteArray,
) : Comparable<ByteString> {
  @Suppress("SetterBackingFieldAssignment")
  internal var hashCode: Int = 0 // 0 if unknown.
    set(value) {
      // Do nothing to avoid IllegalImmutabilityException.
    }

  @Suppress("SetterBackingFieldAssignment")
  internal var utf8: String? = null
    set(value) {
      // Do nothing to avoid IllegalImmutabilityException.
    }

  open fun utf8(): String = commonUtf8()

  open fun base64(): String = commonBase64()

  open fun base64Url(): String = commonBase64Url()

  open fun hex(): String = commonHex()

  fun md5() = digest(Md5())

  fun sha1() = digest(Sha1())

  fun sha256() = digest(Sha256())

  fun sha512() = digest(Sha512())

  /** Returns the 160-bit SHA-1 HMAC of this byte string.  */
  fun hmacSha1(key: ByteString) = digest(Hmac.sha1(key))

  /** Returns the 256-bit SHA-256 HMAC of this byte string.  */
  fun hmacSha256(key: ByteString) = digest(Hmac.sha256(key))

  /** Returns the 512-bit SHA-512 HMAC of this byte string.  */
  fun hmacSha512(key: ByteString) = digest(Hmac.sha512(key))

  internal open fun digest(hashFunction: HashFunction): ByteString {
    hashFunction.update(data, 0, size)
    val digestBytes = hashFunction.digest()
    return ByteString(digestBytes)
  }

  open fun toAsciiLowercase(): ByteString = commonToAsciiLowercase()

  open fun toAsciiUppercase(): ByteString = commonToAsciiUppercase()

  open fun substring(beginIndex: Int = 0, endIndex: Int = size): ByteString =
    commonSubstring(beginIndex, endIndex)

  internal open fun internalGet(pos: Int): Byte {
    if (pos >= size || pos < 0) throw ArrayIndexOutOfBoundsException("size=$size pos=$pos")
    return commonGetByte(pos)
  }

  operator fun get(index: Int): Byte = internalGet(index)

  val size
    get() = getSize()

  internal open fun getSize() = commonGetSize()

  open fun toByteArray() = commonToByteArray()

  internal open fun internalArray() = commonInternalArray()

  internal open fun write(buffer: Buffer, offset: Int, byteCount: Int) =
    commonWrite(buffer, offset, byteCount)

  open fun rangeEquals(
    offset: Int,
    other: ByteString,
    otherOffset: Int,
    byteCount: Int,
  ): Boolean = commonRangeEquals(offset, other, otherOffset, byteCount)

  open fun rangeEquals(
    offset: Int,
    other: ByteArray,
    otherOffset: Int,
    byteCount: Int,
  ): Boolean = commonRangeEquals(offset, other, otherOffset, byteCount)

  open fun copyInto(
    offset: Int = 0,
    target: ByteArray,
    targetOffset: Int = 0,
    byteCount: Int,
  ) = commonCopyInto(offset, target, targetOffset, byteCount)

  fun startsWith(prefix: ByteString) = commonStartsWith(prefix)

  fun startsWith(prefix: ByteArray) = commonStartsWith(prefix)

  fun endsWith(suffix: ByteString) = commonEndsWith(suffix)

  fun endsWith(suffix: ByteArray) = commonEndsWith(suffix)

  fun indexOf(other: ByteString, fromIndex: Int = 0) = indexOf(other.internalArray(), fromIndex)

  open fun indexOf(other: ByteArray, fromIndex: Int = 0) = commonIndexOf(other, fromIndex)

  fun lastIndexOf(other: ByteString, fromIndex: Int = size) = commonLastIndexOf(other, fromIndex)

  open fun lastIndexOf(other: ByteArray, fromIndex: Int = size) = commonLastIndexOf(other, fromIndex)

  override fun equals(other: Any?) = commonEquals(other)

  override fun hashCode() = commonHashCode()

  override fun compareTo(other: ByteString) = commonCompareTo(other)

  /**
   * Returns a human-readable string that describes the contents of this byte string. Typically this
   * is a string like `[text=Hello]` or `[hex=0000ffff]`.
   */
  override fun toString() = commonToString()

  companion object {
    val EMPTY: ByteString = ByteString(byteArrayOf())

    fun of(vararg data: Byte) = commonOf(data)

    fun ByteArray.toByteString(offset: Int = 0, byteCount: Int = size): ByteString =
      commonToByteString(offset, byteCount)

    fun String.encodeUtf8(): ByteString = commonEncodeUtf8()

    fun String.decodeBase64(): ByteString? = commonDecodeBase64()

    fun String.decodeHex() = commonDecodeHex()
  }
}
