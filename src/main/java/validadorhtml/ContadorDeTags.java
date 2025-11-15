/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package validadorhtml;

/**
 *
 * @author Master
 */

public class ContadorDeTags implements Comparable<ContadorDeTags> {
    private final String tag;
    private int quantidade;
    

    public ContadorDeTags(String tag, int quantidade) {
        this.tag = tag;
        this.quantidade = quantidade;
    }

    public String getTag() {
        return tag;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void incrementar() {
        quantidade++;
    }

    @Override
    public int compareTo(ContadorDeTags outra) {
        return this.tag.compareToIgnoreCase(outra.tag);
    }
}
  