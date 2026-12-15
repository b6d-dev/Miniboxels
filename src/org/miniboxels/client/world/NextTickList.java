package org.miniboxels.client.world;

import java.util.BitSet;

public class NextTickList {
    private final int size;
    private BitSet current;
    private BitSet next;
    private int cursor = -1;

    public NextTickList(int size) {
        this.size = size;
        this.current = new BitSet(size);
        this.next = new BitSet(size);
    }

    public void queue(int index) {
        if (index >= 0 && index < this.size) {
            this.next.set(index);
        }
    }

    public void nextTick() {
        BitSet tmp = this.current;
        this.current = this.next;
        this.next = tmp;
        this.next.clear();
        this.cursor = this.current.length() - 1;
    }

    public boolean hasNext() {
        return this.cursor >= 0 && this.current.previousSetBit(this.cursor) >= 0;
    }

    public int next() {
        int i = this.cursor >= 0 ? this.current.previousSetBit(this.cursor) : -1;
        if (i >= 0) {
            this.cursor = i - 1;
        }
        return i;
    }

    public void clear() {
        this.current.clear();
        this.next.clear();
        this.cursor = -1;
    }

    public boolean isEmpty() {
        return !this.hasNext() && this.next.isEmpty();
    }
}
