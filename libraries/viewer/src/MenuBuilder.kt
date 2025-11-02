package viewer

import java.awt.event.ActionListener
import java.io.File
import javax.swing.JMenu
import javax.swing.JMenuBar
import javax.swing.JMenuItem
import javax.xml.parsers.DocumentBuilderFactory

object MenuBuilder {

    fun fromTemplate(filePath: String, actionListener: ActionListener?): JMenuBar {
        val menuBar = JMenuBar()
        val file = File(filePath)
        val documentBuilderFactory = DocumentBuilderFactory.newInstance()
        val documentBuilder = documentBuilderFactory.newDocumentBuilder()
        val document = documentBuilder.parse(file)
        val menus = document.getElementsByTagName("menu")
        for (i in 0..<menus.length) {
            val menu = menus.item(i)
            val nodes = menu.childNodes
            val menuAtt = menu.attributes
            val menuName = menuAtt.getNamedItem("name")
            val jmenu = JMenu(menuName.nodeValue)
            for (j in 0..<nodes.length) {
                val item = nodes.item(j)
                if (item.nodeName.equals("item", ignoreCase = true)) {
                    val itemAtt = item.attributes
                    val itemName = itemAtt.getNamedItem("name")
                    val itemAction = itemAtt.getNamedItem("action")
                    val jitem = JMenuItem(itemName.nodeValue)
                    jitem.actionCommand = itemAction.nodeValue
                    jitem.addActionListener(actionListener)
                    jmenu.add(jitem)
                }
            }
            menuBar.add(jmenu)
        }
        return menuBar
    }

}
