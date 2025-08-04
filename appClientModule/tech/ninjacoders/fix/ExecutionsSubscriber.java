package tech.ninjacoders.fix;

import quickfix.fix44.ExecutionReport;
import quickfix.fix44.OrderCancelReject;

public interface ExecutionsSubscriber {

	public void updateExecution(ExecutionReport executionReport);
	public void updateReject(OrderCancelReject cancelReject);
}
