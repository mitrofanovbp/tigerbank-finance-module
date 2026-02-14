package com.mitrofanovbp.tigerbank.io.format;

import com.mitrofanovbp.tigerbank.io.FinanceSnapshot;

public interface SnapshotFormatCodec {
    SnapshotFormat format();
    String serialize(FinanceSnapshot snapshot);
    FinanceSnapshot deserialize(String text);
}
