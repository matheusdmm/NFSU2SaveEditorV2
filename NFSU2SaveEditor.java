import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;

public class NFSU2SaveEditor extends JFrame {
    private static final int OFFSET_DINHEIRO = 0xA16A;
    private static final int OFFSET_REP = 0xA16E;
    private static final int OFFSET_NIVEL = 0xA172;
    private static final int OFFSET_CORRIDAS_GANHAS = 0xA176;
    private static final int OFFSET_CORRIDAS_PERDIDAS = 0xA17A;

    private byte[] saveData;
    private String filePath;

    private JTextField txtFilePath;
    private JTextField txtDinheiro;
    private JTextField txtReputacao;
    private JTextField txtNivel;
    private JTextField txtCorridasGanhas;
    private JTextField txtCorridasPerdidas;
    private JTextArea txtHexView;
    private JTextArea txtAnaliseCompleta;
    private JLabel lblStatus;
    private JButton btnAbrir;
    private JButton btnSalvar;
    private JButton btnAplicar;
    private JButton btnLerTudo;
    private JButton btnAnalisar;
    private JTabbedPane tabbedPane;
    private DefaultTableModel tableModel;
    private JTable tableValores;
    private JTextField txtBuscarValor;
    private JTextArea txtResultadosBusca;
    private JComboBox<String> cmbTipoBusca;

    public NFSU2SaveEditor() {
        setTitle("Need for Speed Underground 2 - Save Editor Pro");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Painel superior - Arquivo
        JPanel pnlArquivo = new JPanel(new BorderLayout(5, 5));
        pnlArquivo.setBorder(new TitledBorder("Arquivo de Save"));

        txtFilePath = new JTextField();
        txtFilePath.setEditable(false);

        JPanel pnlBotoesArquivo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnAbrir = new JButton("Abrir Save");
        btnAbrir.addActionListener(e -> abrirArquivo());

        btnLerTudo = new JButton("📖 Ler Todos os Valores");
        btnLerTudo.setEnabled(false);
        btnLerTudo.addActionListener(e -> lerTodosValores());

        pnlBotoesArquivo.add(btnAbrir);
        pnlBotoesArquivo.add(btnLerTudo);

        pnlArquivo.add(txtFilePath, BorderLayout.CENTER);
        pnlArquivo.add(pnlBotoesArquivo, BorderLayout.EAST);

        // Painel com abas
        tabbedPane = new JTabbedPane();

        // Aba 1: Edição
        JPanel pnlEdicao = criarPainelEdicao();
        tabbedPane.addTab("✏️ Editar", pnlEdicao);

        // Aba 2: Análise Completa
        JPanel pnlAnalise = criarPainelAnalise();
        tabbedPane.addTab("🔍 Análise Completa", pnlAnalise);

        // Aba 3: Visualização Hex
        JPanel pnlHex = criarPainelHex();
        tabbedPane.addTab("🔢 Hexadecimal", pnlHex);

        // Aba 4: Tabela de Valores
        JPanel pnlTabela = criarPainelTabela();
        tabbedPane.addTab("📊 Todos os Valores", pnlTabela);

        // Aba 5: Buscar Offsets
        JPanel pnlBusca = criarPainelBusca();
        tabbedPane.addTab("🔎 Buscar Offsets", pnlBusca);

        // Painel inferior - Status e Salvar
        JPanel pnlInferior = new JPanel(new BorderLayout(5, 5));

        lblStatus = new JLabel("Nenhum arquivo carregado");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        btnSalvar = new JButton("💾 Salvar Save");
        btnSalvar.setEnabled(false);
        btnSalvar.addActionListener(e -> salvarArquivo());

        pnlInferior.add(lblStatus, BorderLayout.CENTER);
        pnlInferior.add(btnSalvar, BorderLayout.EAST);

        add(pnlArquivo, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(pnlInferior, BorderLayout.SOUTH);

        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JPanel criarPainelEdicao() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlCampos = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Dinheiro
        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlCampos.add(new JLabel("💵 Dinheiro:"), gbc);
        gbc.gridx = 1;
        txtDinheiro = new JTextField(15);
        pnlCampos.add(txtDinheiro, gbc);
        gbc.gridx = 2;
        JButton btnMaxDinheiro = new JButton("MAX");
        btnMaxDinheiro.addActionListener(e -> txtDinheiro.setText("999999"));
        pnlCampos.add(btnMaxDinheiro, gbc);

        // Reputação
        gbc.gridx = 0;
        gbc.gridy = 1;
        pnlCampos.add(new JLabel("⭐ Reputação:"), gbc);
        gbc.gridx = 1;
        txtReputacao = new JTextField(15);
        pnlCampos.add(txtReputacao, gbc);
        gbc.gridx = 2;
        JButton btnMaxRep = new JButton("MAX");
        btnMaxRep.addActionListener(e -> txtReputacao.setText("999999"));
        pnlCampos.add(btnMaxRep, gbc);

        // Nível
        gbc.gridx = 0;
        gbc.gridy = 2;
        pnlCampos.add(new JLabel("🎯 Nível:"), gbc);
        gbc.gridx = 1;
        txtNivel = new JTextField(15);
        pnlCampos.add(txtNivel, gbc);
        gbc.gridx = 2;
        JButton btnMaxNivel = new JButton("MAX");
        btnMaxNivel.addActionListener(e -> txtNivel.setText("100"));
        pnlCampos.add(btnMaxNivel, gbc);

        // Corridas Ganhas
        gbc.gridx = 0;
        gbc.gridy = 3;
        pnlCampos.add(new JLabel("🏆 Corridas Ganhas:"), gbc);
        gbc.gridx = 1;
        txtCorridasGanhas = new JTextField(15);
        pnlCampos.add(txtCorridasGanhas, gbc);

        // Corridas Perdidas
        gbc.gridx = 0;
        gbc.gridy = 4;
        pnlCampos.add(new JLabel("❌ Corridas Perdidas:"), gbc);
        gbc.gridx = 1;
        txtCorridasPerdidas = new JTextField(15);
        pnlCampos.add(txtCorridasPerdidas, gbc);
        gbc.gridx = 2;
        JButton btnZerarPerdas = new JButton("Zerar");
        btnZerarPerdas.addActionListener(e -> txtCorridasPerdidas.setText("0"));
        pnlCampos.add(btnZerarPerdas, gbc);

        // Botão Aplicar
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        btnAplicar = new JButton("✅ Aplicar Todas as Alterações");
        btnAplicar.setEnabled(false);
        btnAplicar.setFont(new Font(btnAplicar.getFont().getName(), Font.BOLD, 14));
        btnAplicar.addActionListener(e -> aplicarAlteracoes());
        pnlCampos.add(btnAplicar, gbc);

        panel.add(pnlCampos, BorderLayout.NORTH);

        return panel;
    }

    private JPanel criarPainelBusca() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel superior - Controles de busca
        JPanel pnlControles = new JPanel(new GridBagLayout());
        pnlControles.setBorder(new TitledBorder("Buscar Valor no Save"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label e campo de busca
        gbc.gridx = 0;
        gbc.gridy = 0;
        pnlControles.add(new JLabel("Valor a buscar:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtBuscarValor = new JTextField(15);
        txtBuscarValor.setToolTipText("Digite o valor exato que você tem no jogo (ex: 115 para $115)");
        pnlControles.add(txtBuscarValor, gbc);

        // Tipo de dado
        gbc.gridx = 2;
        gbc.weightx = 0;
        String[] tipos = { "Int32 (4 bytes)", "Int16 (2 bytes)", "Byte (1 byte)" };
        cmbTipoBusca = new JComboBox<>(tipos);
        pnlControles.add(cmbTipoBusca, gbc);

        // Botão buscar
        gbc.gridx = 3;
        JButton btnBuscar = new JButton("🔍 Buscar");
        btnBuscar.addActionListener(e -> buscarValorNoSave());
        pnlControles.add(btnBuscar, gbc);

        // Instruções
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        JLabel lblInstrucoes = new JLabel("<html><b>Como usar:</b> Veja o valor no jogo (ex: $115), " +
                "digite aqui e clique em Buscar. A ferramenta mostrará todos os offsets onde esse valor aparece.</html>");
        lblInstrucoes.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        pnlControles.add(lblInstrucoes, gbc);

        // Área de resultados
        txtResultadosBusca = new JTextArea();
        txtResultadosBusca.setEditable(false);
        txtResultadosBusca.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultados = new JScrollPane(txtResultadosBusca);

        panel.add(pnlControles, BorderLayout.NORTH);
        panel.add(scrollResultados, BorderLayout.CENTER);

        return panel;
    }

    private void buscarValorNoSave() {
        if (saveData == null) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, carregue um arquivo de save primeiro!",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int valorBuscar = Integer.parseInt(txtBuscarValor.getText());
            String tipo = (String) cmbTipoBusca.getSelectedItem();

            StringBuilder resultado = new StringBuilder();
            resultado.append("═══════════════════════════════════════════════════════════════\n");
            resultado.append("   BUSCA DE OFFSET - Valor: ").append(valorBuscar).append("\n");
            resultado.append("═══════════════════════════════════════════════════════════════\n\n");

            int encontrados = 0;

            if (tipo.startsWith("Int32")) {
                // Buscar como Int32 (4 bytes, little-endian)
                resultado.append("🔍 Buscando como Int32 (4 bytes, little-endian)...\n\n");

                for (int i = 0; i <= saveData.length - 4; i++) {
                    int valor = readInt32(i);
                    if (valor == valorBuscar) {
                        encontrados++;
                        resultado.append(String.format("✅ ENCONTRADO no offset: 0x%04X (%d)\n", i, i));
                        resultado.append(String.format("   Bytes: %s\n", bytesToHex(saveData, i, 4)));
                        resultado.append(String.format("   Contexto:\n"));

                        // Mostrar contexto (16 bytes antes e depois)
                        int ctxStart = Math.max(0, i - 16);
                        int ctxEnd = Math.min(saveData.length, i + 20);
                        resultado.append("   ");
                        for (int j = ctxStart; j < ctxEnd; j++) {
                            if (j == i)
                                resultado.append("[");
                            resultado.append(String.format("%02X ", saveData[j] & 0xFF));
                            if (j == i + 3)
                                resultado.append("]");
                        }
                        resultado.append("\n\n");
                    }
                }

            } else if (tipo.startsWith("Int16")) {
                // Buscar como Int16 (2 bytes, little-endian)
                resultado.append("🔍 Buscando como Int16 (2 bytes, little-endian)...\n\n");

                for (int i = 0; i <= saveData.length - 2; i++) {
                    int valor = (saveData[i] & 0xFF) | ((saveData[i + 1] & 0xFF) << 8);
                    if (valor == valorBuscar) {
                        encontrados++;
                        resultado.append(String.format("✅ ENCONTRADO no offset: 0x%04X (%d)\n", i, i));
                        resultado.append(String.format("   Bytes: %s\n", bytesToHex(saveData, i, 2)));
                        resultado.append("\n");
                    }
                }

            } else {
                // Buscar como Byte
                resultado.append("🔍 Buscando como Byte (1 byte)...\n\n");

                if (valorBuscar >= 0 && valorBuscar <= 255) {
                    for (int i = 0; i < saveData.length; i++) {
                        if ((saveData[i] & 0xFF) == valorBuscar) {
                            encontrados++;
                            resultado.append(String.format("✅ ENCONTRADO no offset: 0x%04X (%d)\n", i, i));
                            resultado.append(String.format("   Byte: %02X\n\n", saveData[i] & 0xFF));
                        }
                    }
                } else {
                    resultado.append("❌ Valor fora do range de byte (0-255)\n\n");
                }
            }

            resultado.append("─────────────────────────────────────────────────────────────\n");
            resultado.append(String.format("Total de ocorrências encontradas: %d\n", encontrados));
            resultado.append("─────────────────────────────────────────────────────────────\n\n");

            if (encontrados > 0) {
                resultado.append("💡 DICA: Anote os offsets encontrados acima.\n");
                resultado.append("   Mude o valor no jogo e busque novamente.\n");
                resultado.append("   O offset correto será aquele que mudou junto!\n");
            } else {
                resultado.append("❌ Nenhuma ocorrência encontrada.\n");
                resultado.append("   Verifique se o valor está correto.\n");
                resultado.append("   O valor pode estar criptografado ou em outro formato.\n");
            }

            txtResultadosBusca.setText(resultado.toString());
            txtResultadosBusca.setCaretPosition(0);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, insira um número válido!",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel criarPainelAnalise() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAnalisar = new JButton("🔍 Analisar Save Completo");
        btnAnalisar.setEnabled(false);
        btnAnalisar.addActionListener(e -> analisarSaveCompleto());
        pnlBotoes.add(btnAnalisar);

        txtAnaliseCompleta = new JTextArea();
        txtAnaliseCompleta.setEditable(false);
        txtAnaliseCompleta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollAnalise = new JScrollPane(txtAnaliseCompleta);

        panel.add(pnlBotoes, BorderLayout.NORTH);
        panel.add(scrollAnalise, BorderLayout.CENTER);

        return panel;
    }

    private JPanel criarPainelHex() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtHexView = new JTextArea();
        txtHexView.setEditable(false);
        txtHexView.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollHex = new JScrollPane(txtHexView);

        panel.add(scrollHex, BorderLayout.CENTER);

        return panel;
    }

    private JPanel criarPainelTabela() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] colunas = { "Campo", "Valor Atual", "Offset", "Hex" };
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableValores = new JTable(tableModel);
        tableValores.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tableValores.getColumnModel().getColumn(0).setPreferredWidth(200);
        tableValores.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableValores.getColumnModel().getColumn(2).setPreferredWidth(100);
        tableValores.getColumnModel().getColumn(3).setPreferredWidth(150);

        JScrollPane scrollTable = new JScrollPane(tableValores);
        panel.add(scrollTable, BorderLayout.CENTER);

        return panel;
    }

    private void abrirArquivo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                // Aceitar diretórios e arquivos SEM extensão ou .usr
                if (f.isDirectory())
                    return true;
                String name = f.getName();
                return !name.contains(".") || name.toLowerCase().endsWith(".usr");
            }

            public String getDescription() {
                return "NFSU2 Save Files (sem extensão ou *.usr)";
            }
        });

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                carregarSave(file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Erro ao carregar arquivo: " + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void carregarSave(String path) throws IOException {
        filePath = path;
        saveData = Files.readAllBytes(Paths.get(path));

        txtFilePath.setText(path);
        lblStatus.setText("✅ Arquivo carregado: " + new File(path).getName() +
                " (" + saveData.length + " bytes)");

        // Ler valores automaticamente
        lerTodosValores();

        btnAplicar.setEnabled(true);
        btnSalvar.setEnabled(true);
        btnLerTudo.setEnabled(true);
        btnAnalisar.setEnabled(true);
    }

    private void lerTodosValores() {
        if (saveData == null)
            return;

        // Ler valores dos offsets
        int dinheiro = readInt32(OFFSET_DINHEIRO);
        int reputacao = readInt32(OFFSET_REP);
        int nivel = readInt32(OFFSET_NIVEL);
        int ganhas = readInt32(OFFSET_CORRIDAS_GANHAS);
        int perdidas = readInt32(OFFSET_CORRIDAS_PERDIDAS);

        // Atualizar campos
        txtDinheiro.setText(String.valueOf(dinheiro));
        txtReputacao.setText(String.valueOf(reputacao));
        txtNivel.setText(String.valueOf(nivel));
        txtCorridasGanhas.setText(String.valueOf(ganhas));
        txtCorridasPerdidas.setText(String.valueOf(perdidas));

        // Atualizar tabela
        atualizarTabela();

        // Atualizar visualização hex
        atualizarVisualizacaoHex();

        lblStatus.setText("📖 Valores lidos com sucesso!");
    }

    private void atualizarTabela() {
        tableModel.setRowCount(0);

        int dinheiro = readInt32(OFFSET_DINHEIRO);
        int reputacao = readInt32(OFFSET_REP);
        int nivel = readInt32(OFFSET_NIVEL);
        int ganhas = readInt32(OFFSET_CORRIDAS_GANHAS);
        int perdidas = readInt32(OFFSET_CORRIDAS_PERDIDAS);

        tableModel.addRow(new Object[] {
                "💵 Dinheiro",
                String.format("$%,d", dinheiro),
                String.format("0x%04X", OFFSET_DINHEIRO),
                bytesToHex(saveData, OFFSET_DINHEIRO, 4)
        });

        tableModel.addRow(new Object[] {
                "⭐ Reputação",
                String.format("%,d", reputacao),
                String.format("0x%04X", OFFSET_REP),
                bytesToHex(saveData, OFFSET_REP, 4)
        });

        tableModel.addRow(new Object[] {
                "🎯 Nível",
                String.valueOf(nivel),
                String.format("0x%04X", OFFSET_NIVEL),
                bytesToHex(saveData, OFFSET_NIVEL, 4)
        });

        tableModel.addRow(new Object[] {
                "🏆 Corridas Ganhas",
                String.valueOf(ganhas),
                String.format("0x%04X", OFFSET_CORRIDAS_GANHAS),
                bytesToHex(saveData, OFFSET_CORRIDAS_GANHAS, 4)
        });

        tableModel.addRow(new Object[] {
                "❌ Corridas Perdidas",
                String.valueOf(perdidas),
                String.format("0x%04X", OFFSET_CORRIDAS_PERDIDAS),
                bytesToHex(saveData, OFFSET_CORRIDAS_PERDIDAS, 4)
        });

        // Adicionar estatísticas calculadas
        if (ganhas + perdidas > 0) {
            double winRate = (ganhas * 100.0) / (ganhas + perdidas);
            tableModel.addRow(new Object[] {
                    "📈 Taxa de Vitória",
                    String.format("%.2f%%", winRate),
                    "Calculado",
                    "-"
            });
        }
    }

    private void analisarSaveCompleto() {
        if (saveData == null)
            return;

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════\n");
        sb.append("   ANÁLISE COMPLETA DO SAVE - NFS UNDERGROUND 2\n");
        sb.append("═══════════════════════════════════════════════════════════════\n\n");

        sb.append("📁 INFORMAÇÕES DO ARQUIVO\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        sb.append(String.format("Nome: %s\n", new File(filePath).getName()));
        sb.append(String.format("Tamanho: %,d bytes\n", saveData.length));
        sb.append(String.format("Caminho: %s\n\n", filePath));

        sb.append("💰 ESTATÍSTICAS FINANCEIRAS E PROGRESSÃO\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        int dinheiro = readInt32(OFFSET_DINHEIRO);
        int reputacao = readInt32(OFFSET_REP);
        int nivel = readInt32(OFFSET_NIVEL);

        sb.append(String.format("Dinheiro: $%,d\n", dinheiro));
        sb.append(String.format("Reputação: %,d pontos\n", reputacao));
        sb.append(String.format("Nível: %d\n\n", nivel));

        sb.append("🏁 ESTATÍSTICAS DE CORRIDAS\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        int ganhas = readInt32(OFFSET_CORRIDAS_GANHAS);
        int perdidas = readInt32(OFFSET_CORRIDAS_PERDIDAS);
        int total = ganhas + perdidas;

        sb.append(String.format("Corridas Ganhas: %d\n", ganhas));
        sb.append(String.format("Corridas Perdidas: %d\n", perdidas));
        sb.append(String.format("Total de Corridas: %d\n", total));

        if (total > 0) {
            double winRate = (ganhas * 100.0) / total;
            sb.append(String.format("Taxa de Vitória: %.2f%%\n", winRate));
            sb.append(String.format("Taxa de Derrota: %.2f%%\n\n", 100 - winRate));
        } else {
            sb.append("Nenhuma corrida disputada ainda.\n\n");
        }

        sb.append("🔧 INFORMAÇÕES TÉCNICAS\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        sb.append(
                String.format("Offset Dinheiro: 0x%04X (%d decimal) ✅ CONFIRMADO\n", OFFSET_DINHEIRO, OFFSET_DINHEIRO));
        sb.append(String.format("Offset Reputação: 0x%04X (Estimado - use Buscar Offsets)\n", OFFSET_REP));
        sb.append(String.format("Offset Nível: 0x%04X (Estimado - use Buscar Offsets)\n", OFFSET_NIVEL));
        sb.append(String.format("Offset Corridas Ganhas: 0x%04X (Estimado)\n", OFFSET_CORRIDAS_GANHAS));
        sb.append(String.format("Offset Corridas Perdidas: 0x%04X (Estimado)\n\n", OFFSET_CORRIDAS_PERDIDAS));

        sb.append("🔍 ANÁLISE DE INTEGRIDADE\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        sb.append("NFSU2 NÃO usa checksum para validação de save.\n");
        sb.append("O arquivo pode ser editado diretamente sem recalcular hash.\n\n");

        sb.append("═══════════════════════════════════════════════════════════════\n");
        sb.append("Análise concluída em: " + java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        sb.append("\n═══════════════════════════════════════════════════════════════\n");

        txtAnaliseCompleta.setText(sb.toString());
        txtAnaliseCompleta.setCaretPosition(0);
        tabbedPane.setSelectedIndex(1); // Mudar para aba de análise
    }

    private void aplicarAlteracoes() {
        if (saveData == null)
            return;

        try {
            int dinheiro = Integer.parseInt(txtDinheiro.getText());
            int reputacao = Integer.parseInt(txtReputacao.getText());
            int nivel = Integer.parseInt(txtNivel.getText());
            int ganhas = Integer.parseInt(txtCorridasGanhas.getText());
            int perdidas = Integer.parseInt(txtCorridasPerdidas.getText());

            writeInt32(OFFSET_DINHEIRO, dinheiro);
            writeInt32(OFFSET_REP, reputacao);
            writeInt32(OFFSET_NIVEL, nivel);
            writeInt32(OFFSET_CORRIDAS_GANHAS, ganhas);
            writeInt32(OFFSET_CORRIDAS_PERDIDAS, perdidas);

            atualizarVisualizacaoHex();
            atualizarTabela();
            lblStatus.setText("✅ Alterações aplicadas! Use 'Salvar Save' para gravar no arquivo.");

            JOptionPane.showMessageDialog(this,
                    "Alterações aplicadas com sucesso!\n" +
                            "Não esqueça de salvar o arquivo.",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, insira apenas números válidos em todos os campos!",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarArquivo() {
        if (saveData == null)
            return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ ATENÇÃO: Deseja salvar as alterações?\n\n" +
                        "Um backup será criado automaticamente.\n" +
                        "Arquivo: " + new File(filePath).getName(),
                "Confirmar Salvamento",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Fazer backup com timestamp
                String timestamp = java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
                String backupPath = filePath + "." + timestamp + ".backup";

                Files.copy(Paths.get(filePath), Paths.get(backupPath),
                        StandardCopyOption.REPLACE_EXISTING);

                // NÃO recalcular checksum - NFSU2 não usa!
                // O código Go original não faz isso

                // Salvar diretamente
                Files.write(Paths.get(filePath), saveData);

                lblStatus.setText("💾 Save salvo com sucesso! Backup: " +
                        new File(backupPath).getName());

                JOptionPane.showMessageDialog(this,
                        "✅ Save editado e salvo com sucesso!\n\n" +
                                "Backup criado: " + new File(backupPath).getName() +
                                "\n\nCarregue o save no jogo para verificar!",
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "❌ Erro ao salvar arquivo: " + ex.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void atualizarVisualizacaoHex() {
        StringBuilder sb = new StringBuilder();
        sb.append("Offset    00 01 02 03 04 05 06 07 08 09 0A 0B 0C 0D 0E 0F    ASCII\n");
        sb.append("────────  ───────────────────────────────────────────────  ────────────────\n");

        // Mostrar área ao redor do offset do dinheiro (CONFIRMADO)
        int startOffset = Math.max(0, OFFSET_DINHEIRO - 128);
        int endOffset = Math.min(saveData.length, OFFSET_DINHEIRO + 256);

        for (int i = startOffset; i < endOffset; i += 16) {
            // Destacar a linha que contém o offset do dinheiro
            if (i <= OFFSET_DINHEIRO && OFFSET_DINHEIRO < i + 16) {
                sb.append(String.format("%08X► ", i));
            } else {
                sb.append(String.format("%08X  ", i));
            }

            StringBuilder ascii = new StringBuilder();
            for (int j = 0; j < 16 && i + j < endOffset; j++) {
                byte b = saveData[i + j];

                // Destacar o offset exato do dinheiro
                if (i + j == OFFSET_DINHEIRO) {
                    sb.append("«");
                }

                sb.append(String.format("%02X ", b & 0xFF));

                if (i + j == OFFSET_DINHEIRO + 3) {
                    sb.append("» ");
                }

                char c = (b >= 32 && b <= 126) ? (char) b : '.';
                ascii.append(c);
            }

            for (int j = endOffset - i; j < 16 && j >= 0; j++) {
                sb.append("   ");
            }

            sb.append("  ").append(ascii).append("\n");
        }

        sb.append("\n");
        sb.append("Legenda: «XX XX XX XX» = Dinheiro (offset 0xA16A confirmado)\n");
        sb.append("         ► = Linha com offset importante\n");

        txtHexView.setText(sb.toString());
        txtHexView.setCaretPosition(0);
    }

    private String bytesToHex(byte[] data, int offset, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length && offset + i < data.length; i++) {
            sb.append(String.format("%02X ", data[offset + i] & 0xFF));
        }
        return sb.toString().trim();
    }

    private int readInt32(int offset) {
        if (offset + 3 >= saveData.length)
            return 0;
        return (saveData[offset] & 0xFF) |
                ((saveData[offset + 1] & 0xFF) << 8) |
                ((saveData[offset + 2] & 0xFF) << 16) |
                ((saveData[offset + 3] & 0xFF) << 24);
    }

    private void writeInt32(int offset, int value) {
        if (offset + 3 >= saveData.length)
            return;
        saveData[offset] = (byte) (value & 0xFF);
        saveData[offset + 1] = (byte) ((value >> 8) & 0xFF);
        saveData[offset + 2] = (byte) ((value >> 16) & 0xFF);
        saveData[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            NFSU2SaveEditor editor = new NFSU2SaveEditor();
            editor.setVisible(true);
        });
    }
}