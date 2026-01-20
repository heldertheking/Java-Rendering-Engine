package panel;

import polyhedron.Polyhedron;
import polyhedron.RenderObjectManager;

import javax.swing.*;

public class NewRenderObjectPanel extends JFrame {
    private static final RenderObjectManager renderObjectManager = RenderObjectManager.getInstance();

    public NewRenderObjectPanel(Polyhedron polyhedron) {
        super("New Render Object");


        JButton button = new JButton("Create");
        button.addActionListener(e -> renderObjectManager.addRenderObject(polyhedron));
    }
}
