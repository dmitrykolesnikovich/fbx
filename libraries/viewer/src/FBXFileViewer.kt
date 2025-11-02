package viewer

import java.awt.BorderLayout
import javax.swing.JFrame
import javax.swing.JMenuBar
import javax.swing.JScrollPane
import javax.swing.JTree
import javax.swing.tree.DefaultTreeModel

object FBXFileViewer {

    val tree: JTree = JTree(DefaultTreeModel(null))

    fun start() {
        val actionHandler = ActionHandler()
        val menuBar: JMenuBar = MenuBuilder.fromTemplate("D:/workspace/fbx/libraries/viewer/res/menu.xml", actionHandler)
        val pane = JScrollPane(tree)
        val frame = JFrame("FBX File Viewer")
        frame.layout = BorderLayout()
        frame.setSize(700, 500)
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)
        frame.add(menuBar, BorderLayout.NORTH)
        frame.add(pane, BorderLayout.CENTER)
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }

}
