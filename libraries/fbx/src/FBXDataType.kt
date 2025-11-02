package com.lukaseichberg.fbxloader

enum class FBXDataType(private val size: Int, val category: FBXDataCategory) {

    SHORT(2, FBXDataCategory.BASIC),
    BOOLEAN(1, FBXDataCategory.BASIC),
    INT(4, FBXDataCategory.BASIC),
    FLOAT(4, FBXDataCategory.BASIC),
    DOUBLE(8, FBXDataCategory.BASIC),
    LONG(8, FBXDataCategory.BASIC),
    FLOAT_ARRAY(4, FBXDataCategory.ARRAY),
    DOUBLE_ARRAY(8, FBXDataCategory.ARRAY),
    LONG_ARRAY(8, FBXDataCategory.ARRAY),
    INT_ARRAY(4, FBXDataCategory.ARRAY),
    BOOLEAN_ARRAY(1, FBXDataCategory.ARRAY),
    RAW(0, FBXDataCategory.SPECIAL),
    STRING(0, FBXDataCategory.SPECIAL);

    fun size(): Int = size
    fun category(): FBXDataCategory? = category
    fun isCategory(category: FBXDataCategory?): Boolean = this.category == category
    val isArray: Boolean get() = category == FBXDataCategory.ARRAY

}
