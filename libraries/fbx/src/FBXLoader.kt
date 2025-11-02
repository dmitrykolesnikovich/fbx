package com.lukaseichberg.fbxloader

import com.lukaseichberg.fbxloader.FBXDataType.*
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.util.zip.InflaterInputStream

object FBXLoader {

    private val FBX_FILE_HEADER: ByteArray =
        byteArrayOf(0x4B, 0x61, 0x79, 0x64, 0x61, 0x72, 0x61, 0x20, 0x46, 0x42, 0x58, 0x20, 0x42, 0x69, 0x6E, 0x61, 0x72, 0x79, 0x20, 0x20, 0x00, 0x1A, 0x00)

    lateinit var buffer: ByteBuffer

    fun loadFBXFile(filePath: String): FBXFile {
        val file = File(filePath)
        buffer = ByteBuffer.wrap(Files.readAllBytes(file.toPath()))
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        val header = getBytes(FBX_FILE_HEADER.size)
        if (!header.contentEquals(FBX_FILE_HEADER)) {
            error("Invalid header")
        }
        val version: Long = uInt
        val rootNode = FBXNode(file.getName(), null)
        var childNode: FBXNode?
        while ((readNodeRecord(null).also { childNode = it }) != null) {
            rootNode.add(childNode!!)
        }
        return FBXFile(file.absolutePath, version.toInt(), rootNode)
    }

    private fun readNodeRecord(parent: FBXNode?): FBXNode? {
        val endOffset: Long = uInt
        if (endOffset == 0L) return null
        val numProperties: Long = uInt
        uInt
        val name = getString(byte)
        val node = FBXNode(name, null)
        for (i in 0..<numProperties) {
            val dataType: FBXDataType = dataType
            val data = getData(dataType)
            val property = FBXProperty(dataType, data, node)
            node.add(property)
        }
        if (buffer.position() < endOffset) {
            while (buffer.position() < (endOffset - 13)) {
                val child = readNodeRecord(node)
                if (child != null) {
                    node.add(child)
                }
            }
            val lastBytes = getBytes(13)
            for (b in lastBytes) {
                if (b.toInt() != 0) {
                    error("Null-Record error")
                }
            }
        }
        if (buffer.position().toLong() != endOffset) {
            error("EndOffset error")
        }
        return node
    }

    private fun getData(dataType: FBXDataType): Any {
        when (dataType.category()) {
            FBXDataCategory.BASIC -> return getDataBasic(dataType)
            FBXDataCategory.ARRAY -> return getDataArray(dataType)
            FBXDataCategory.SPECIAL -> return getDataSpecial(dataType)
            else -> error("Unknown data type '$dataType'")
        }
    }

    private fun getDataBasic(dataType: FBXDataType): Any {
        when (dataType) {
            FBXDataType.SHORT -> return buffer.getShort()
            FBXDataType.BOOLEAN -> return byte == 1
            FBXDataType.INT -> return buffer.getInt()
            FBXDataType.FLOAT -> return buffer.getFloat()
            FBXDataType.DOUBLE -> return buffer.getDouble()
            FBXDataType.LONG -> return buffer.getLong()
            else -> error("Unknown basic data type '$dataType'")
        }
    }

    private fun getDataSpecial(dataType: FBXDataType): Any {
        when (dataType) {
            FBXDataType.STRING -> return getString(uInt.toInt())
            FBXDataType.RAW -> return getBytes(uInt.toInt())
            else -> error("Unknown special data type '$dataType'")
        }
    }

    private fun getDataArray(dataType: FBXDataType): Any {
        val arrayLength = uInt.toInt()
        val encoding = uInt.toInt()
        val compressedLength = uInt.toInt()
        var data = getBytes(compressedLength)
        if (encoding == 1) {
            data = inflate(data)
        }
        if (data.size != arrayLength * dataType.size()) {
            error("Array data length error")
        }
        val dataBuffer: ByteBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        when (dataType) {
            FLOAT_ARRAY -> {
                val floats = FloatArray(arrayLength)
                var i = 0
                while (i < arrayLength) {
                    floats[i] = dataBuffer.getFloat()
                    i++
                }
                return floats
            }
            DOUBLE_ARRAY -> {
                val doubles = DoubleArray(arrayLength)
                var i = 0
                while (i < arrayLength) {
                    doubles[i] = dataBuffer.getDouble()
                    i++
                }
                return doubles
            }
            LONG_ARRAY -> {
                val longs = LongArray(arrayLength)
                var i = 0
                while (i < arrayLength) {
                    longs[i] = dataBuffer.getLong()
                    i++
                }
                return longs
            }
            INT_ARRAY -> {
                val ints = IntArray(arrayLength)
                var i = 0
                while (i < arrayLength) {
                    ints[i] = dataBuffer.getInt()
                    i++
                }
                return ints
            }
            BOOLEAN_ARRAY -> {
                val bools = BooleanArray(arrayLength)
                var i = 0
                while (i < arrayLength) {
                    bools[i] = dataBuffer.get().toInt() == 1
                    i++
                }
                return bools
            }
            else -> {
                error("Unknown array data type '$dataType'")
            }
        }
    }

    private fun inflate(data: ByteArray): ByteArray {
        val gzis = InflaterInputStream(ByteArrayInputStream(data))
        val out = ByteArrayOutputStream()
        val newBuffer = ByteArray(1024)
        while (gzis.available() > 0) {
            val l = gzis.read(newBuffer)
            if (l > 0) {
                out.write(newBuffer, 0, l)
            }
        }
        return out.toByteArray()
    }

    private fun getBytes(length: Int): ByteArray {
        val data = ByteArray(length)
        buffer.get(data)
        return data
    }

    private fun getString(length: Int): String {
        return String(getBytes(length))
    }

    private val dataType: FBXDataType
        get() {
            val dataType: Char = char
            when (dataType) {
                'Y' -> return FBXDataType.SHORT
                'C' -> return FBXDataType.BOOLEAN
                'I' -> return FBXDataType.INT
                'F' -> return FBXDataType.FLOAT
                'D' -> return FBXDataType.DOUBLE
                'L' -> return FBXDataType.LONG
                'f' -> return FLOAT_ARRAY
                'd' -> return DOUBLE_ARRAY
                'l' -> return LONG_ARRAY
                'i' -> return INT_ARRAY
                'b' -> return BOOLEAN_ARRAY
                'S' -> return FBXDataType.STRING
                'R' -> return FBXDataType.RAW
                else -> error("Unknown data type '$dataType'")
            }
        }

    private val char: Char get() = Char(buffer.get().toUShort())
    private val byte: Int get() = buffer.get().toInt() and 0xFF
    private val uInt: Long get() = buffer.getInt().toLong() and 0x00000000FFFFFFFFL

}
