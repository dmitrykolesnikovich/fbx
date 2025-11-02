package com.lukaseichberg.fbxviewer

import com.lukaseichberg.fbxloader.FBXDataType
import com.lukaseichberg.fbxloader.FBXFile
import com.lukaseichberg.fbxloader.FBXNode
import com.lukaseichberg.fbxloader.FBXProperty
import java.util.*
import javax.swing.tree.DefaultMutableTreeNode

object FBXTree {
    fun generate(file: FBXFile): DefaultMutableTreeNode {
        val rootNode = file.getRootNode()

        val root = DefaultMutableTreeNode("[FBXFile] " + rootNode.name)
        root.add(DefaultMutableTreeNode("[FBXFileHeader] Kaydara FBX Binary  [0x1A, 0x00] " + file.version))

        val count = rootNode.getNumChildren()
        for (i in 0..<count) {
            root.add(FBXTree.genTreeNode(rootNode.getChild(i), i))
        }
        return root
    }

    private fun genTreeNode(node: FBXNode, index: Int): DefaultMutableTreeNode {
        val treeNode = DefaultMutableTreeNode("[FBXNode " + index + "] " + node.name)

        val propertyCount = node.getNumProperties()
        for (i in 0..<propertyCount) {
            treeNode.add(FBXTree.genTreeProperty(node.getProperty(i), i))
        }
        val nodeCount = node.getNumChildren()
        for (i in 0..<nodeCount) {
            treeNode.add(FBXTree.genTreeNode(node.getChild(i), i))
        }
        return treeNode
    }

    private fun genTreeProperty(property: FBXProperty, index: Int): DefaultMutableTreeNode {
        val treeNode = DefaultMutableTreeNode("[FBXProperty " + index + "] " + getDataString(property))
        if (property.dataType.isArray() || property.dataType == FBXDataType.RAW) {
            val data = getDataStringArray(property)
            for (d in data!!) {
                val dataNode = DefaultMutableTreeNode(d)
                treeNode.add(dataNode)
            }
        }
        return treeNode
    }

    fun getDataString(property: FBXProperty): String? {
        val dataType = property.dataType
        val data = property.data

        when (dataType) {
            FBXDataType.SHORT -> return "short: " + data as Short
            FBXDataType.BOOLEAN -> return "boolean: " + data as Boolean
            FBXDataType.INT -> return "int: " + data as Int
            FBXDataType.FLOAT -> return "float: " + data as Float
            FBXDataType.DOUBLE -> return "double: " + data as Double
            FBXDataType.LONG -> return "long: " + data as Long
            FBXDataType.FLOAT_ARRAY -> return "float[" + (data as FloatArray).size + "]"
            FBXDataType.DOUBLE_ARRAY -> return "double[" + (data as DoubleArray).size + "]"
            FBXDataType.LONG_ARRAY -> return "long[" + (data as LongArray).size + "]"
            FBXDataType.INT_ARRAY -> return "int[" + (data as IntArray).size + "]"
            FBXDataType.BOOLEAN_ARRAY -> return "boolean[" + (data as BooleanArray).size + "]"
            FBXDataType.STRING -> return "String(" + (data as String).length + "): \"" + data + "\""
            FBXDataType.RAW -> return "RAW(" + (data as ByteArray).size + ")"
            else -> return null
        }
    }

    fun getDataStringArray(property: FBXProperty): Array<String?>? {
        val dataType = property.dataType
        val data = property.data

        if (!dataType.isArray() && dataType != FBXDataType.RAW) {
            return null
        }

        val stringArray: Array<String?>?

        when (dataType) {
            FBXDataType.FLOAT_ARRAY -> {
                val floats = data as FloatArray
                stringArray = arrayOfNulls<String>(floats.size)
                var i = 0
                while (i < floats.size) {
                    stringArray[i] = "[" + i + "]: " + floats[i].toString()
                    i++
                }
                return stringArray
            }
            FBXDataType.DOUBLE_ARRAY -> {
                val doubles = data as DoubleArray
                stringArray = arrayOfNulls<String>(doubles.size)
                var i = 0
                while (i < doubles.size) {
                    stringArray[i] = "[" + i + "]: " + doubles[i].toString()
                    i++
                }
                return stringArray
            }
            FBXDataType.LONG_ARRAY -> {
                val longs = data as LongArray
                stringArray = arrayOfNulls<String>(longs.size)
                var i = 0
                while (i < longs.size) {
                    stringArray[i] = "[" + i + "]: " + longs[i].toString()
                    i++
                }
                return stringArray
            }
            FBXDataType.INT_ARRAY -> {
                val ints = data as IntArray
                stringArray = arrayOfNulls<String>(ints.size)
                var i = 0
                while (i < ints.size) {
                    stringArray[i] = "[" + i + "]: " + ints[i].toString()
                    i++
                }
                return stringArray
            }
            FBXDataType.BOOLEAN_ARRAY -> {
                val bools = data as BooleanArray
                stringArray = arrayOfNulls<String>(bools.size)
                var i = 0
                while (i < bools.size) {
                    stringArray[i] = "[" + i + "]: " + bools[i].toString()
                    i++
                }
                return stringArray
            }
            FBXDataType.RAW -> {
                val bytes = data as ByteArray
                stringArray = arrayOfNulls<String>(bytes.size)
                var i = 0
                while (i < bytes.size) {
                    stringArray[i] = String.format("%1$08X", i) + ": 0x" + (bytes[i].toInt() and 0xFF).toString(16).uppercase(Locale.getDefault())
                    i++
                }
                return stringArray
            }
            else -> return null

        }
    }
}
