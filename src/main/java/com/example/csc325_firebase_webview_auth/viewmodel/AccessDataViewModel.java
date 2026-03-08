package com.example.csc325_firebase_webview_auth.viewmodel;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AccessDataViewModel {

	private final StringProperty userFirstName = new SimpleStringProperty();
	private final StringProperty userLastName  = new SimpleStringProperty();
	private final ReadOnlyBooleanWrapper writePossible = new ReadOnlyBooleanWrapper();

	public AccessDataViewModel() {
		writePossible.bind(userFirstName.isNotEmpty().and(userLastName.isNotEmpty()));
	}

	public StringProperty userFirstNameProperty() { return userFirstName; }
	public StringProperty userLastNameProperty()  { return userLastName; }
	public ReadOnlyBooleanProperty isWritePossibleProperty() { return writePossible.getReadOnlyProperty(); }
}