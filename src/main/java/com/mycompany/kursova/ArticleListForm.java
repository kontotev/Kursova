package com.mycompany.kursova;

import java.awt.event.KeyEvent;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ArticleListForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(ArticleListForm.class.getName());
    private final DefaultListModel<Article> listModel = new DefaultListModel<>();
    private final DefaultComboBoxModel<Article> comboModel = new DefaultComboBoxModel<>();
    private final String[] COLUMNS = {"Код", "Група", "Заглавие", "ISBN", "Цена", "Издателство"};
    
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private List<Article> shown = new ArrayList<>();
    private int total = 0;
    private final Connect db;
    private final ArticleRepository articleRepo;

    public ArticleListForm(Connect db) {
        this.db = db;
        this.articleRepo = new ArticleRepository(this.db);
        initComponents();
        setLocationRelativeTo(null);
        lstArticles.setModel(listModel);
        cmbArticle.setModel(comboModel);
        tblArticles.setModel(tableModel);
        tblArticles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fillGroups();
        applyFilter();
    }

    private void fillGroups() {
        cmbGroup.removeAllItems();
        cmbGroup.addItem("Всички");
        try {
            for (String g : articleRepo.loadGroups()) {
                cmbGroup.addItem(g);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void show(List<Article> data) {
        shown = data;
        listModel.clear();
        comboModel.removeAllElements();
        tableModel.setRowCount(0);
        for (Article a : data) {
            listModel.addElement(a);
            comboModel.addElement(a);
            tableModel.addRow(a.getProperties());
        }
        lblCount.setText("Показани: " + listModel.getSize() + " от " + total);
    }

    private String selectedGroup() {
        if (cmbGroup.getSelectedIndex() <= 0) {
            return null;
        }
        return (String) cmbGroup.getSelectedItem();
    }

    private void applyFilter() {
        try {
            total = articleRepo.count();
            List<Article> fromDb = articleRepo.loadFiltered(selectedGroup(), txtSearch.getText());
            List<Article> result = new ArrayList<>();
            for (Article a : fromDb) {
                if (rbCheap.isSelected() && a.getUnitPrice() > 25.0) {
                    continue;
                }
                if (rbExpensive.isSelected() && a.getUnitPrice() <= 25.0) {
                    continue;
                }
                result.add(a);
            }
            show(result);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Article selected() {
        int row = tblArticles.getSelectedRow();
        if (row < 0) {
            lblCount.setText("Маркирайте артикул в таблицата.");
            return null;
        }
        return shown.get(row);
    }

    private void deleteSelected() {
        Article a = selected();
        if (a == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Да изтрия ли " + a + "?", "Изтриване",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                if (articleRepo.delete(a.getArticleID()) == 0) {
                    JOptionPane.showMessageDialog(this, "Артикулът не е в базата.");
                    return;
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Грешка в базата", JOptionPane.ERROR_MESSAGE);
                return;
            }
            applyFilter();
        }
    }

    private void showDetails() {
        Article a = selected();
        if (a == null) {
            return;
        }
        lblDetails.setText(a.getArticleID() + " | " + a.getName()
                + " | ISBN: " + a.getBarcode() + " | Изд.: " + a.getSupplierName());
    }

    private void editPrice() {
        Article a = selected();
        if (a == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(this,
                "Нова цена за " + a.getName() + ":",
                String.format("%.2f", a.getUnitPrice()));
        if (input == null) {
            return;
        }
        try {
            double newPrice = Double.parseDouble(input.trim().replace(',', '.'));
            if (newPrice <= 0) {
                JOptionPane.showMessageDialog(this, "Цената трябва да е положителна.");
                return;
            }
            if (articleRepo.updatePrice(a.getArticleID(), newPrice) > 0) {
                applyFilter();
                lblDetails.setText("Обновена цена: " + a.getName() + " -> " + String.format("%.2f", newPrice) + " лв.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Невалидна цена.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void newArticle() {
        JTextField txtId = new JTextField();
        JTextField txtGroup = new JTextField("ХЛ");
        JTextField txtName = new JTextField();
        JTextField txtBarcode = new JTextField();
        JTextField txtPrice = new JTextField();
        Object[] content = {
            "Код (напр. B014):", txtId,
            "Група (ХЛ/УЧ/ДЕ/КА):", txtGroup,
            "Заглавие:", txtName,
            "ISBN:", txtBarcode,
            "Цена:", txtPrice
        };
        int answer = JOptionPane.showConfirmDialog(this, content, "Нов артикул",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        if (txtId.getText().isBlank() || txtName.getText().isBlank() || txtPrice.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Код, заглавие и цена са задължителни.",
                    "Непълни данни", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double price = Double.parseDouble(txtPrice.getText().trim().replace(',', '.'));
            Article a = new Article(
                    txtId.getText().trim(),
                    txtGroup.getText().trim(),
                    txtName.getText().trim(),
                    txtBarcode.getText().trim(),
                    price,
                    "SU01"
            );
            articleRepo.insert(a);
            fillGroups();
            applyFilter();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Невалидна цена.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("articles.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8)) {
            out.println("Код;Група;Заглавие;ISBN;Цена;Издателство");
            for (Article a : shown) {
                out.printf("%s;%s;%s;%s;%.2f;%s%n",
                        a.getArticleID(), a.getArticleGroup(), a.getName(),
                        a.getBarcode(), a.getUnitPrice(), a.getSupplierName());
            }
            lblDetails.setText("Експортирани " + shown.size() + " реда в " + file.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Грешка при запис на CSV: " + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgPrice = new javax.swing.ButtonGroup();
        popRow = new javax.swing.JPopupMenu();
        miDetails = new javax.swing.JMenuItem();
        miEditPrice = new javax.swing.JMenuItem();
        miDelete = new javax.swing.JMenuItem();
        miNew = new javax.swing.JMenuItem();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstArticles = new javax.swing.JList<>();
        lblCount = new javax.swing.JLabel();
        lblDetails = new javax.swing.JLabel();
        rbAll = new javax.swing.JRadioButton();
        rbCheap = new javax.swing.JRadioButton();
        rbExpensive = new javax.swing.JRadioButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblArticles = new javax.swing.JTable();
        btnDelete = new javax.swing.JButton();
        cmbGroup = new javax.swing.JComboBox<>();
        cmbArticle = new javax.swing.JComboBox<>();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnExportCsv = new javax.swing.JButton();

        miDetails.setText("Подробности");
        miDetails.addActionListener(this::miDetailsActionPerformed);
        popRow.add(miDetails);

        miEditPrice.setText("Промени цена...");
        miEditPrice.addActionListener(this::miEditPriceActionPerformed);
        popRow.add(miEditPrice);

        miDelete.setText("Изтрий");
        miDelete.addActionListener(this::miDeleteActionPerformed);
        popRow.add(miDelete);

        miNew.setText("Нов артикул");
        miNew.addActionListener(this::miNewActionPerformed);
        popRow.add(miNew);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Каталог артикули - КнигоСвят");

        jScrollPane1.setViewportView(lstArticles);

        lblCount.setText("Показани:");

        lblDetails.setText("Изберете артикул за подробности");

        bgPrice.add(rbAll);
        rbAll.setSelected(true);
        rbAll.setText("Всички цени");
        rbAll.addActionListener(this::rbAllActionPerformed);

        bgPrice.add(rbCheap);
        rbCheap.setText("До 25 лв.");
        rbCheap.addActionListener(this::rbCheapActionPerformed);

        bgPrice.add(rbExpensive);
        rbExpensive.setText("Над 25 лв.");
        rbExpensive.addActionListener(this::rbExpensiveActionPerformed);

        tblArticles.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Код", "Група", "Заглавие", "ISBN", "Цена", "Издателство"
            }
        ));
        tblArticles.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tblArticlesMousePressed(evt);
            }
        });
        tblArticles.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblArticlesKeyPressed(evt);
            }
        });
        jScrollPane2.setViewportView(tblArticles);

        btnDelete.setText("Изтрий маркирания ред");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        cmbGroup.addActionListener(this::cmbGroupActionPerformed);

        cmbArticle.addActionListener(this::cmbArticleActionPerformed);

        btnSearch.setText("Търси");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        btnExportCsv.setText("Експорт CSV");
        btnExportCsv.addActionListener(this::btnExportCsvActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblDetails, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(8, 8, 8)
                        .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnExportCsv)
                        .addGap(176, 176, 176))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 329, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtSearch, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnSearch))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(cmbGroup, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(rbAll, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(rbCheap, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(rbExpensive, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cmbArticle, javax.swing.GroupLayout.Alignment.LEADING, 0, 289, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 566, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnSearch))
                                .addGap(18, 18, 18)
                                .addComponent(rbAll)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(rbCheap)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(rbExpensive)
                                .addGap(24, 24, 24)
                                .addComponent(cmbGroup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(24, 24, 24)
                                .addComponent(cmbArticle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addComponent(lblCount))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDelete)
                    .addComponent(btnExportCsv))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 21, Short.MAX_VALUE)
                .addComponent(lblDetails)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void rbAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbAllActionPerformed
        applyFilter();
    }//GEN-LAST:event_rbAllActionPerformed

    private void rbCheapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbCheapActionPerformed
        applyFilter();
    }//GEN-LAST:event_rbCheapActionPerformed

    private void rbExpensiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbExpensiveActionPerformed
        applyFilter();
    }//GEN-LAST:event_rbExpensiveActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        deleteSelected();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void cmbGroupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGroupActionPerformed
        applyFilter();
    }//GEN-LAST:event_cmbGroupActionPerformed

    private void cmbArticleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbArticleActionPerformed
        Article sel = (Article) cmbArticle.getSelectedItem();
        if (sel == null) {
            return;
        }
        lblDetails.setText(sel.getArticleID() + " | " + sel.getName()
                + " | " + sel.getSupplierName() + " | " + String.format("%.2f лв.", sel.getUnitPrice()));
    }//GEN-LAST:event_cmbArticleActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        applyFilter();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnExportCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportCsvActionPerformed
        exportCsv();
    }//GEN-LAST:event_btnExportCsvActionPerformed

    private void miDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miDetailsActionPerformed
        showDetails();
    }//GEN-LAST:event_miDetailsActionPerformed

    private void miEditPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miEditPriceActionPerformed
        editPrice();
    }//GEN-LAST:event_miEditPriceActionPerformed

    private void miDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miDeleteActionPerformed
        deleteSelected();
    }//GEN-LAST:event_miDeleteActionPerformed

    private void miNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miNewActionPerformed
        newArticle();
    }//GEN-LAST:event_miNewActionPerformed

    private void tblArticlesMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblArticlesMousePressed
        if (!SwingUtilities.isRightMouseButton(evt)) {
            return;
        }
        int row = tblArticles.rowAtPoint(evt.getPoint());
        if (row >= 0) {
            tblArticles.setRowSelectionInterval(row, row);
            popRow.show(evt.getComponent(), evt.getX(), evt.getY());
        }
    }//GEN-LAST:event_tblArticlesMousePressed

    private void tblArticlesKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblArticlesKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_DELETE) {
            deleteSelected();
        }
    }//GEN-LAST:event_tblArticlesKeyPressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgPrice;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnExportCsv;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<Article> cmbArticle;
    private javax.swing.JComboBox<String> cmbGroup;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblDetails;
    private javax.swing.JList<Article> lstArticles;
    private javax.swing.JMenuItem miDelete;
    private javax.swing.JMenuItem miDetails;
    private javax.swing.JMenuItem miEditPrice;
    private javax.swing.JMenuItem miNew;
    private javax.swing.JPopupMenu popRow;
    private javax.swing.JRadioButton rbAll;
    private javax.swing.JRadioButton rbCheap;
    private javax.swing.JRadioButton rbExpensive;
    private javax.swing.JTable tblArticles;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
