package validadorhtml;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class Grafico extends javax.swing.JFrame {

    private DefaultTableModel model;

    public Grafico() {
        initComponents();
        model = (DefaultTableModel) tabelaTags.getModel();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        panel = new javax.swing.JPanel();
        analisar = new javax.swing.JButton();
        textArea = new javax.swing.JTextField();
        arq = new javax.swing.JLabel();
        scroll1 = new javax.swing.JScrollPane();
        retorno = new javax.swing.JTextArea();
        scroll2 = new javax.swing.JScrollPane();
        tabelaTags = new javax.swing.JTable();

        panel.setLayout(new javax.swing.GroupLayout(panel));
        javax.swing.GroupLayout panelLayout = new javax.swing.GroupLayout(panel);
        panel.setLayout(panelLayout);
        panelLayout.setHorizontalGroup(
                panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 100, Short.MAX_VALUE)
        );
        panelLayout.setVerticalGroup(
                panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        analisar.setText("Analisar");
        analisar.addActionListener(this::analisarActionPerformed);

        arq.setText("Caminho: ");

        retorno.setColumns(15);
        retorno.setRows(5);
        scroll1.setViewportView(retorno);

        tabelaTags.setModel(new javax.swing.table.DefaultTableModel(
                new Object [][] {},
                new String [] {
                        "Tag", "Nr de ocorrências"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        scroll2.setViewportView(tabelaTags);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap(12, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(layout.createSequentialGroup()
                                                .addComponent(arq, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(textArea, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(analisar))
                                        .addComponent(scroll1)
                                        .addComponent(scroll2, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
                                .addGap(8, 8, 8))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(analisar)
                                        .addComponent(textArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(arq))
                                .addGap(12, 12, 12)
                                .addComponent(scroll1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(scroll2, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }

    private void analisarActionPerformed(ActionEvent evt) {
        JFileChooser chooser = new JFileChooser();

        chooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Arquivos HTML", "html", "htm");
        chooser.setFileFilter(filter);

        int result = chooser.showOpenDialog(Grafico.this);
        if (result != JFileChooser.APPROVE_OPTION) {
            retorno.setText("Nenhum arquivo selecionado");
        }

        File selectedFile = chooser.getSelectedFile();
        retorno.setText("Arquivo selecionado: " + selectedFile.getAbsolutePath());

        if (!selectedFile.exists()) {
            JOptionPane.showMessageDialog(this,
                    "O arquivo não existe.\n" + selectedFile.getAbsolutePath(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }

        if (!selectedFile.canRead()) {
            JOptionPane.showMessageDialog(this,
                    "Você não tem permissão para ler este arquivo.\n" + selectedFile.getAbsolutePath(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }

        String fileName = selectedFile.getName().toLowerCase();
        if (!fileName.endsWith(".html") && !fileName.endsWith(".htm")) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um arquivo HTML.\nArquivo selecionado: " + fileName,
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }


        try {
            ValidadorHTML validador = new ValidadorHTML();

            ErroLeitura erro = validador.validarHTML(selectedFile);

            if (erro != null) {

                model.setRowCount(0);


                retorno.setText("Erro:\n" +
                        "Linha: " + erro.getLinha() + "\n" +
                        "Tag encontrada: " + erro.getTag() + "\n" +
                        "Problema: " + erro.getMensagem());

                textArea.setText(selectedFile.getAbsolutePath());
                return;
            }


            ListaEncadeada<ContadorDeTags> tags = validador.contarTags(selectedFile);

            model.setRowCount(0);


            List<ContadorDeTags> listaTags = new ArrayList<>();
            NoLista<ContadorDeTags> atual = tags.getPrimeiro();
            while (atual != null) {
                if (atual.getInfo() != null) {
                    listaTags.add(atual.getInfo());
                }
                atual = atual.getProximo();
            }


            ContadorDeTags[] arrayTags = listaTags.toArray(new ContadorDeTags[0]);
            AlgoritmoQuickSort<ContadorDeTags> quickSort = new AlgoritmoQuickSort<>();
            quickSort.setInfo(arrayTags);
            quickSort.ordenar();


            int totalTags = 0;
            for (ContadorDeTags tc : arrayTags) {
                model.addRow(new Object[]{tc.getTag(), tc.getQuantidade()});
                totalTags++;
            }


            retorno.setText("O arquivo está bem formatado.");
            textArea.setText(selectedFile.getAbsolutePath());

        } catch (Exception e) {

            retorno.setText("Erro inesperado:\n" + e.getMessage());

        }
    }
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Grafico.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            new Grafico().setVisible(true);
        });
    }


    private javax.swing.JButton analisar;
    private javax.swing.JLabel arq;
    private javax.swing.JPanel panel;
    private javax.swing.JScrollPane scroll1;
    private javax.swing.JScrollPane scroll2;
    private javax.swing.JTextArea retorno;
    private javax.swing.JTable tabelaTags;
    private javax.swing.JTextField textArea;
}