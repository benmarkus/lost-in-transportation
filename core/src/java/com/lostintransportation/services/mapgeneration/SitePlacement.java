package com.lostintransportation.services.mapgeneration;

record SitePlacement(int tileCode, int topRow, int leftCol, int size) {

    int centerRow() {
        return topRow + size / 2;
    }

    int centerCol() {
        return leftCol + size / 2;
    }
}
