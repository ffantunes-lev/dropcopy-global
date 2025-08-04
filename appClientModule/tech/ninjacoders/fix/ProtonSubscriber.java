package tech.ninjacoders.fix;


import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.Session;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.OrderCancelReject;





public class ProtonSubscriber implements ExecutionsSubscriber { 
	
	private BlockingQueue<ExecutionReport> execReportQueue = new LinkedBlockingQueue<ExecutionReport>();
	
	private MessageProducer messageProducer;
	private Session jmsSession;

	public ProtonSubscriber(MessageProducer messageProducer, Session jmsSession) {
		
		this.messageProducer = messageProducer;
		this.jmsSession = jmsSession;

	}
	
	 public void startConsumer() {
	        new Thread(() -> {
	            try {
	                while (true) {
	                  
	                    
	                    processQueue(execReportQueue.take());
	                }
	            } catch (Exception e) {
	                Thread.currentThread().interrupt();
	            }
	        }).start();
	    }
	 
	 



	@Override
	public synchronized void updateExecution(ExecutionReport executionReport) {


		try {
			execReportQueue.put(executionReport);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}

	
	
	
	


	public synchronized void processQueue(ExecutionReport executionReport) {
		
		
		//System.out.println("TradesSubscriber processQueue");

	
		try {
			
	
			
			ObjectMessage message;

			switch (executionReport.getOrdStatus().getValue()) {
			case '0':
				
				
				message = jmsSession.createObjectMessage(executionReport);
				
				//messageProducer.send(message);
				
//				System.out.println("new " + executionReport.getAccount().getValue() + " " + (executionReport.get(new Side()).getValue()) + " " + executionReport.getSymbol().getValue() + " " + executionReport.getPrice().getValue() + " " +
//						" " + executionReport.getOrderQty().getValue());
				
				
				break;
				
			case '1':

//				if (executionReport.getExecType().getValue() == 'D') {
//					System.out.println("RESTATED ORDER");
//					break;
//				}

//				System.out.println("partial " + executionReport.getAccount().getValue() + " "
//						+ (executionReport.get(new Side()).getValue()) + " " + executionReport.getSymbol().getValue()
//						+ " " + executionReport.getPrice().getValue() + " " + " "
//						+ executionReport.getOrderQty().getValue() + " " + executionReport.getLastQty().getValue());

				message = jmsSession.createObjectMessage(executionReport);
				
				messageProducer.send(message);

				break;

			case '2':
//				System.out.println("filled " + executionReport.getAccount().getValue() + " "
//						+ (executionReport.get(new Side()).getValue()) + " " + executionReport.getSymbol().getValue()
//						+ " " + executionReport.getPrice().getValue() + " " + " "
//						+ executionReport.getOrderQty().getValue() + " " + executionReport.getLastQty().getValue());

				message = jmsSession.createObjectMessage(executionReport);
				
				messageProducer.send(message);

				break;

			case '4':
//				System.out.println("canceled " + executionReport.getAccount().getValue() + " " + (executionReport.get(new Side()).getValue()) + " " + executionReport.getSymbol().getValue()  );
				
				//message = jmsSession.createObjectMessage(executionReport);
				
				//messageProducer.send(message);
						
				break;

			case '5':
//				System.out.println("replaced " + executionReport.getAccount().getValue() + " " + (executionReport.get(new Side()).getValue()) + " " + executionReport.getSymbol().getValue() + " " + executionReport.getPrice().getValue() + " " +
//						" " + executionReport.getOrderQty().getValue() ); //+ executionReport.getOrderQty().getValue() );
//				
				//message = jmsSession.createObjectMessage(executionReport);
				
				//messageProducer.send(message);
				break;

			}

		

		} catch (Exception e) {
			
			e.printStackTrace();
		}

	}

	@Override
	public void updateReject(OrderCancelReject cancelReject) {

	}

}
