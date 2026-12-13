package com.mycompany.kursova;

import java.awt.Color;
import java.awt.Image;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

public class MainForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(MainForm.class.getName());
    private boolean bOnlyReqFields = false;
    private final Color normalBg;
    private final Connect db;
    private final ArticleRepository articleRepo;
    private final DefaultComboBoxModel<Supplier> suppliers = new DefaultComboBoxModel<>();
    private SwingWorker<Void, String> clockWorker;

    public MainForm(Connect db) {
        this.db = db;
        this.articleRepo = new ArticleRepository(this.db);
        initComponents();
        setLocationRelativeTo(null);
        normalBg = txtName.getBackground();

        cmbGroup.removeAllItems();
        for (String g : new String[] {"ХЛ", "УЧ", "ДЕ", "КА"}) {
            cmbGroup.addItem(g);
        }
        cmbSupplier.setModel(suppliers);

        loadBookIcon();
        loadSuppliers();
        loadFromDb();
        startClockWorker();
    }

    private void startClockWorker() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        clockWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                while (!isCancelled()) {
                    publish(LocalTime.now().format(fmt));
                    Thread.sleep(1000);
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                if (!chunks.isEmpty()) {
                    lblClock.setText("Час: " + chunks.get(chunks.size() - 1));
                }
            }
        };
        clockWorker.execute();
    }

    private void loadSuppliers() {
        try {
            suppliers.removeAllElements();
            for (Supplier s : articleRepo.loadSuppliers()) {
                suppliers.addElement(s);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromDb() {
        try {
            int count = articleRepo.count();
            lblStatus.setText("В базата има " + count + " артикула.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtArticleID.setText("");
        txtName.setText("");
        txtBarcode.setText("");
        txtUnitPrice.setText("");
        cmbGroup.setSelectedIndex(0);
        if (suppliers.getSize() > 0) {
            cmbSupplier.setSelectedIndex(0);
        }
        lblStatus.setText("Готово");
    }

    private ImageIcon scaled(Image image, int w, int h) {
        return new ImageIcon(image.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    private void loadBookIcon() {
        java.net.URL url = getClass().getResource("/images/book.png");
        if (url == null) {
            lblStatus.setText("Липсва /images/book.png");
            return;
        }
        lblPhoto.setIcon(scaled(new ImageIcon(url).getImage(), 120, 120));
    }

    private boolean reject(JTextField field, String message) {
        field.setBackground(Color.RED);
        field.requestFocus();
        JOptionPane.showMessageDialog(this, message, "Непълни данни",
                JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private boolean formIsValid() {
        JTextField[] fields = {txtArticleID, txtName, txtBarcode, txtUnitPrice};
        for (JTextField f : fields) {
            f.setBackground(normalBg);
        }
        if (txtArticleID.getText().isBlank()) {
            return reject(txtArticleID, "Кодът на артикула е задължителен.");
        }
        if (txtName.getText().isBlank()) {
            return reject(txtName, "Заглавието е задължително.");
        }
        String priceText = txtUnitPrice.getText().trim().replace(',', '.');
        try {
            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                return reject(txtUnitPrice, "Цената трябва да е положително число.");
            }
        } catch (NumberFormatException ex) {
            return reject(txtUnitPrice, "Въведете валидна цена (напр. 24.90).");
        }
        if (cmbSupplier.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Изберете издателство.",
                    "Непълни данни", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    @Override
    public void dispose() {
        if (clockWorker != null) {
            clockWorker.cancel(true);
        }
        super.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlBook = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblArticleID = new javax.swing.JLabel();
        txtArticleID = new javax.swing.JTextField();
        lblGroup = new javax.swing.JLabel();
        cmbGroup = new javax.swing.JComboBox<>();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblBarcode = new javax.swing.JLabel();
        txtBarcode = new javax.swing.JTextField();
        lblUnitPrice = new javax.swing.JLabel();
        txtUnitPrice = new javax.swing.JTextField();
        lblSupplier = new javax.swing.JLabel();
        cmbSupplier = new javax.swing.JComboBox<>();
        pnlButtons = new javax.swing.JPanel();
        btnSample = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        lblPhoto = new javax.swing.JLabel();
        pnlBottom = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        lblClock = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        mnuCatalog = new javax.swing.JMenu();
        miList = new javax.swing.JMenuItem();
        miEmployees = new javax.swing.JMenuItem();
        mnuView = new javax.swing.JMenu();
        miToggleFields = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Книжарница „КнигоСвят“");
        setMinimumSize(new java.awt.Dimension(480, 340));

        pnlBook.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        pnlBook.setLayout(new java.awt.BorderLayout(10, 10));

        pnlFields.setLayout(new java.awt.GridLayout(6, 2, 6, 6));

        lblArticleID.setText("Код (напр. B013)");
        pnlFields.add(lblArticleID);
        pnlFields.add(txtArticleID);

        lblGroup.setText("Категория");
        pnlFields.add(lblGroup);

        cmbGroup.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ХЛ", "УЧ", "ДЕ", "КА" }));
        pnlFields.add(cmbGroup);

        lblName.setText("Заглавие / Артикул");
        pnlFields.add(lblName);
        pnlFields.add(txtName);

        lblBarcode.setText("ISBN / Баркод");
        pnlFields.add(lblBarcode);
        pnlFields.add(txtBarcode);

        lblUnitPrice.setText("Цена (лв.)");
        pnlFields.add(lblUnitPrice);
        pnlFields.add(txtUnitPrice);

        lblSupplier.setText("Издателство");
        pnlFields.add(lblSupplier);
        pnlFields.add(cmbSupplier);

        pnlBook.add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnSample.setText("Примерна книга");
        btnSample.addActionListener(this::btnSampleActionPerformed);
        pnlButtons.add(btnSample);

        btnClear.setText("Изчисти");
        btnClear.addActionListener(this::btnClearActionPerformed);
        pnlButtons.add(btnClear);

        btnAdd.setText("Добави в базата");
        btnAdd.addActionListener(this::btnAddActionPerformed);
        pnlButtons.add(btnAdd);

        pnlBook.add(pnlButtons, java.awt.BorderLayout.SOUTH);

        lblPhoto.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        pnlBook.add(lblPhoto, java.awt.BorderLayout.LINE_END);

        getContentPane().add(pnlBook, java.awt.BorderLayout.CENTER);

        pnlBottom.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 6, 12));
        pnlBottom.setLayout(new java.awt.BorderLayout());

        lblStatus.setText("Готово");
        pnlBottom.add(lblStatus, java.awt.BorderLayout.WEST);

        lblClock.setText("Час: --:--:--");
        pnlBottom.add(lblClock, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlBottom, java.awt.BorderLayout.SOUTH);

        mnuCatalog.setText("Книжарница");

        miList.setText("Каталог артикули...");
        miList.addActionListener(this::miListActionPerformed);
        mnuCatalog.add(miList);

        miEmployees.setText("Служители...");
        miEmployees.addActionListener(this::miEmployeesActionPerformed);
        mnuCatalog.add(miEmployees);

        jMenuBar1.add(mnuCatalog);

        mnuView.setText("Изглед");

        miToggleFields.setText("Показване само на задължителни полета");
        miToggleFields.addActionListener(this::miToggleFieldsActionPerformed);
        mnuView.add(miToggleFields);

        jMenuBar1.add(mnuView);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSampleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSampleActionPerformed
        txtArticleID.setText("B013");
        cmbGroup.setSelectedItem("ХЛ");
        txtName.setText("Бай Ганьо - Алеко Константинов");
        txtBarcode.setText("9789542810134");
        txtUnitPrice.setText("16.50");
        if (suppliers.getSize() > 0) {
            cmbSupplier.setSelectedIndex(0);
        }
    }//GEN-LAST:event_btnSampleActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearFields();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        if (!formIsValid()) {
            return;
        }
        Supplier sup = (Supplier) cmbSupplier.getSelectedItem();
        double price = Double.parseDouble(txtUnitPrice.getText().trim().replace(',', '.'));
        Article a = new Article(
                txtArticleID.getText().trim(),
                cmbGroup.getSelectedItem().toString(),
                txtName.getText().trim(),
                txtBarcode.getText().trim(),
                price,
                sup.getSupplierID(),
                sup.getName()
        );
        try {
            int result = articleRepo.insert(a);
            JOptionPane.showMessageDialog(this,
                    result + " ред добавен: " + a,
                    "Инфо",
                    JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadFromDb();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void miListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miListActionPerformed
        new ArticleListForm(db).setVisible(true);
    }//GEN-LAST:event_miListActionPerformed

    private void miEmployeesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miEmployeesActionPerformed
        new EmployeeForm(db).setVisible(true);
    }//GEN-LAST:event_miEmployeesActionPerformed

    private void miToggleFieldsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miToggleFieldsActionPerformed
        if (!bOnlyReqFields) {
            lblGroup.setVisible(false);
            cmbGroup.setVisible(false);
            lblBarcode.setVisible(false);
            txtBarcode.setVisible(false);
            miToggleFields.setText("Показване на всички полета");
            bOnlyReqFields = true;
        } else {
            lblGroup.setVisible(true);
            cmbGroup.setVisible(true);
            lblBarcode.setVisible(true);
            txtBarcode.setVisible(true);
            miToggleFields.setText("Показване само на задължителни полета");
            bOnlyReqFields = false;
        }
    }//GEN-LAST:event_miToggleFieldsActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnSample;
    private javax.swing.JComboBox<String> cmbGroup;
    private javax.swing.JComboBox<Supplier> cmbSupplier;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JLabel lblArticleID;
    private javax.swing.JLabel lblBarcode;
    private javax.swing.JLabel lblClock;
    private javax.swing.JLabel lblGroup;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblPhoto;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSupplier;
    private javax.swing.JLabel lblUnitPrice;
    private javax.swing.JMenuItem miEmployees;
    private javax.swing.JMenuItem miList;
    private javax.swing.JMenuItem miToggleFields;
    private javax.swing.JMenu mnuCatalog;
    private javax.swing.JMenu mnuView;
    private javax.swing.JPanel pnlBook;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JTextField txtArticleID;
    private javax.swing.JTextField txtBarcode;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtUnitPrice;
    // End of variables declaration//GEN-END:variables
}
