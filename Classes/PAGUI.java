package FMG.Panda;

import java.awt.*;

public class PAGUI
	extends Frame
{
	PA pa;

	// Labels for the PA display
	Label n_capsules, src_address, dst_address, home_address, 
		string_data,UAPort, Local_adaptation, Accum_adaptation;
	
	// Text Field and button for the Plan
	TextField planInput;
	Button applyPlan;
	

	PAGUI(PA pa)
	{
		super("PA");
		this.pa = pa;
	}

	public void initDisplay()
	{
		// Create a window for the PA
		setSize(300, 225);
		
		// 2 rows by 2 columns with 2 pixel point 
		// spaces in between them
		setLayout(new BorderLayout()); 
		
		Panel outputDisplay = new Panel();
		outputDisplay.setLayout(new GridLayout(7, 2, 0, 0));
		
		outputDisplay.add(new Label
				  ("# of capsules received", Label.LEFT));
		n_capsules = new Label("0", Label.LEFT);
		outputDisplay.add(n_capsules);
		
		outputDisplay.add(new Label
				  ("Source address: ", Label.LEFT));
		src_address = new Label("", Label.LEFT);
		outputDisplay.add(src_address);
		
		outputDisplay.add(new Label
				  ("Destination address: ", Label.LEFT));
		dst_address = new Label("", Label.LEFT);
		outputDisplay.add(dst_address);
		
		outputDisplay.add(new Label
				  ("Node address: ", Label.LEFT));
		home_address = new Label("", Label.LEFT);
		
		outputDisplay.add(home_address);
		
		outputDisplay.add(new Label
				  ("UA Port ", Label.LEFT));
		UAPort = new Label("0", Label.LEFT);
		outputDisplay.add(UAPort);
		
		outputDisplay.add(new Label("Local Adpt: ", Label.LEFT));
		Local_adaptation = new Label("", Label.LEFT);
		outputDisplay.add(Local_adaptation);
		
		outputDisplay.add(new Label("Accum. Adpt: ", Label.LEFT));
		Accum_adaptation = new Label("", Label.LEFT);
		outputDisplay.add(Accum_adaptation);
		
		outputDisplay.setSize(300, 150);
		
		// Now the Plan area and button
		Panel planDisplay = new Panel();
		planDisplay.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

                // FIXME:  This next one really should get the real plan ...
		planInput = new TextField("", 10);
		applyPlan = new Button("Apply Plan");
		planDisplay.add(planInput);
		planDisplay.add(applyPlan);
		
		
		Panel topPanel = new Panel();
		topPanel.setLayout(new BorderLayout());
		
		topPanel.add("North", outputDisplay);
		topPanel.add("South", planDisplay);
		
		add("Center", topPanel);
		show();
	}

    public void updateDisplay(int count, 
        String SrcAddress, 
        String Address,
        String Add,
        String Port, 
        String sequence_adaptations,
        String Adaptations) {

        // Show on the screen capsule/Node data
        n_capsules.setText(Integer.toString(count));
        src_address.setText(SrcAddress);
        dst_address.setText(Address);
        home_address.setText(Add);
        UAPort.setText(Port);
        Local_adaptation.setText(sequence_adaptations);
        Accum_adaptation.setText(Adaptations);
    }

    public boolean action(Event evt, Object arg) {
        // FIXME:  Need to handle close...
        if (evt.target.equals(applyPlan)) {
            String newPlan = planInput.getText();

            // Need to fix this with new planning code:
	    // return pa.changePlan(newPlan);
            return true;
        }

        return super.action(evt, arg);
    }
}
