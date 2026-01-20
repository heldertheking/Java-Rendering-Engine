package panel;

import polyhedron.RenderObjectManager;

import javax.swing.*;
import java.util.Optional;

public class AppControlPanel extends JPanel {
    private final JFrame frame;
    private final RenderObjectManager renderObjectManager;

    public AppControlPanel() {
        this.renderObjectManager = RenderObjectManager.getInstance();
        this.frame = new JFrame();

        init();
    }

    private void init() {
        frame.setTitle("App Control Panel");
        frame.setSize(300, 400);
        frame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // Additional UI components and layout setup can be added here

        // 3 Buttons to add renderobject to the scene
        // Button opens NewRenderObjectPanel for each type of Polyhedron
        // e.g., Cube, Cuboid, Sphere
        ImageIcon cubeIcon = Optional.ofNullable(getClass().getClassLoader().getResource("icons/cube.png"))
                .map(ImageIcon::new)
                .orElseGet(() -> {
                    System.err.println("Couldn't find file: icons/cube.png");
                    return null;
                });

        JButton addCubeButton = new JButton();

        addCubeButton.setIcon(cubeIcon);
        addCubeButton.setToolTipText("Add Cube");


        frame.add(addCubeButton);

        frame.setVisible(true);
    }
}
