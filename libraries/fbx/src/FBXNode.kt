package com.lukaseichberg.fbxloader

class FBXNode internal constructor(val name: String, val parent: FBXNode?) {

    private val children: ArrayList<FBXNode> = ArrayList<FBXNode>()
    private val properties: ArrayList<FBXProperty> = ArrayList<FBXProperty>()

    fun add(node: FBXNode) {
        children.add(node)
    }

    fun add(property: FBXProperty) {
        properties.add(property)
    }

    fun getChild(index: Int): FBXNode {
        return children[index]
    }

    fun getNodeFromPath(path: String): FBXNode? {
        val name: Array<String> = path.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        return getFromPath(name, 0)
    }

    fun getFromPath(path: Array<String>, level: Int): FBXNode? {
        val child = getChildByName(path[level])
        if (child != null) {
            if (level < path.size - 1) {
                return child.getFromPath(path, level + 1)
            } else {
                return child
            }
        }
        return null
    }

    fun getChildByName(name: String): FBXNode? {
        for (child in children) {
            if (child.name == name) {
                return child
            }
        }
        return null
    }

//    public List<FBXNode> getChildrenByProperty(FBXDataType dataType, Object value) {
//        List<FBXNode> nodes = new ArrayList<>();
//        for (FBXNode child:children) {
//            int properties = child.getNumProperties();
//            for (int i = 0; i < properties; i++) {
//                FBXProperty property = child.getProperty(i);
//                if (property.getDataType() == dataType) {
//                    if (property.getData() == value) {
//
//                    }
//                }
//            }
//        }
//        return nodes;
//    }

    fun getChildrenByName(name: String): List<FBXNode> {
        val nodes: ArrayList<FBXNode> = ArrayList<FBXNode>()
        for (child in children) {
            if (child.name == name) {
                nodes.add(child)
            }
        }
        return nodes
    }

    val numChildren: Int get() = children.size
    fun getProperty(index: Int): FBXProperty = properties[index]
    val numProperties: Int get() = properties.size

}
