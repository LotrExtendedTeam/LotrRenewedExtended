package com.github.maximuslotro.lotrrextended.common.hiredunits;

public enum ExtendedUnitFormation {
	LINE(0),
	SQUARE(1),
	COLUMN(2),
	WEDGE(3),
	TESTUDO(4),
	CIRCLE(5),
	NONE(6);

	private final int unchangingIndex;

	ExtendedUnitFormation(int pIndex) {
		this.unchangingIndex = pIndex;
	}

	public int getUnchangingIndex() {
		return unchangingIndex;
	}

	public ExtendedUnitFormation next() {
		ExtendedUnitFormation[] values = values();
		return values[(this.getUnchangingIndex() + 1) % values.length];
	}

	public static ExtendedUnitFormation getByUnchangingIndex(int pIndex) {
		for (ExtendedUnitFormation formation : values()) {
			if (formation.getUnchangingIndex() == pIndex) {
				return formation;
			}
		}
		return LINE;
	}
}
