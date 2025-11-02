package com.lukaseichberg.fbxviewer

import com.lukaseichberg.fbxloader.FBXLoader
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.io.File
import java.io.IOException
import java.nio.file.Files
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter
import javax.swing.tree.DefaultTreeModel
import kotlin.system.exitProcess

class ActionHandler : ActionListener {

    private var prevDir: File? = null

    override fun actionPerformed(e: ActionEvent) {
        val command = e.getActionCommand()
        when (command) {
            "FILE_OPEN" -> {
                val chooser = JFileChooser()
                if (prevDir != null) {
                    chooser.setCurrentDirectory(prevDir)
                }
                val filter = FileNameExtensionFilter("FBX File", "fbx")
                chooser.setFileFilter(filter)
                val returnVal = chooser.showOpenDialog(FBXFileViewer.tree)
                if (returnVal == JFileChooser.APPROVE_OPTION) {
                    val filePath = chooser.selectedFile.absolutePath

                    try {
                        val file = FBXLoader.loadFBXFile(filePath)
                        val model = DefaultTreeModel(FBXTree.generate(file))
                        FBXFileViewer.tree.setModel(model)
                    } catch (ex: IOException) {
                        ex.printStackTrace()
                    }
                }
                prevDir = chooser.currentDirectory
            }
            "EXIT" -> exitProcess(0)
            "INFO" -> {
                val aboutFile = File("res/about.txt")
                var text: String? = null
                try {
                    text = Files.readString(aboutFile.toPath())
                } catch (e1: IOException) {
                    e1.printStackTrace()
                }
                JOptionPane.showMessageDialog(null, text, "About", JOptionPane.PLAIN_MESSAGE)
            }
        }
    }

}
