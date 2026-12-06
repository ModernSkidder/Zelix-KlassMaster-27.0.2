package com.zelix.klassmaster.ui;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.awt.event.ActionEvent;
import java.io.IOException;

public interface PropertyEditListener {
    void onEditAction(ActionEvent actionEvent) throws ZKMException, IOException;

    void onEditTextChanged(String text);
}
