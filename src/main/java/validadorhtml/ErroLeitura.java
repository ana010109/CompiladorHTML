/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package validadorhtml;

/**
 *
 * @author Master
 */
public class ErroLeitura {
    private final int linha;
    private final String tag;
    private final String mensagem;

    public ErroLeitura(int linha, String tag, String mensagem) {
        this.linha = linha;
        this.tag = tag;
        this.mensagem = mensagem;
    }

    // Getters
    public int getLinha() { return linha; }
    public String getTag() { return tag; }
    public String getMensagem() { return mensagem; }

    @Override
    public String toString() {
        return String.format("Linha %d: [%s] - %s", linha, tag, mensagem);
    }
}