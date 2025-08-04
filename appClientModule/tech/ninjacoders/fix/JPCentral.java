package tech.ninjacoders.fix;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.naming.NamingException;
import quickfix.field.NoContraBrokers;
import quickfix.field.NoPartyIDs;
import quickfix.field.PartyID;
import quickfix.field.PartyIDSource;
import quickfix.field.PartyRole;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.OrderCancelReject;
import quickfix.fix44.component.Parties;
import vc.com.lev.ejbclient.LevRemoteAgent;
import vc.com.lev.entity.Broker;
import vc.com.lev.entity.Buyer;
import vc.com.lev.entity.Dma;
import vc.com.lev.entity.Leg;
import vc.com.lev.entity.Seller;
import vc.com.lev.entity.Trade;
import vc.com.lev.entity.Trader;
import quickfix.StringField;

public class JPCentral implements ExecutionsSubscriber {

	private Map<Integer,String> corretoras;

	private LevRemoteAgent levRemoteAgent;
	
	//private Map<String, Trade> mapaRolagens = new HashMap<String, Trade>();
	
	
	private Map<String, Trade> mapaEDS = new HashMap<String, Trade>();
	
	private Map<String, Integer> legsCounterMap = new HashMap<String,Integer>();
	
	
	private static final Map<String, String> jpMap = Map.of(
			
			"278", "Banco JP Morgan SA",
			"286", "JP MORGAN OVERSEAS CAPITAL LLC",
			"288", "JP MORGAN CHASE BANK, NATIONAL ASSOCIATION – BANCO JP MORGAN AS",
			"287", "LAWTON MULT EXCLUSIVO FI CP IE"
			);
	
	
	private static final Map<String, String> tradersMap = Map.of(
			"GC746100", "Guilherme Contato",
			"LN746101", "Lucas Nascimento",
			"AK746102", "Alberto Kurimori",
			"CK746103", "César Kenzo", 
			"ACY746104", "Ana Cristina Yumi",
			"TWG746105", "Tamara Wajnberg",
			"GSN746106", "Guilherme Soares do Nascimento"
			
			);
	
	
//	"I077649", "Guilherme Contato",
//	"R433355", "Tamara Wajnberg"
	
	
	
	private static final Map<String, String> dmaMap = Map.of(

			
			"I077649", "GC746100", //"Guilherme Contato",
			"R433355", "TWG746105" //"Tamara Wajnberg",
			
			);


	public JPCentral() {
	
		try {
			levRemoteAgent = new LevRemoteAgent();
			corretoras = levRemoteAgent.getCorretoras();
		} catch (NamingException e) {
			
			e.printStackTrace();
		}
	}
	
	
	public synchronized boolean processLegs(ExecutionReport execution, Trade trade) {
		
//		public synchronized boolean processRolagem(ExecutionReport execution, Trade trade) {
			
			try {
				
				
				
				if(execution.getMultiLegReportingType().getValue() == '3') { //MULTI_LEG_SECURITY MsgSeqNum=10730 // 2 = INDIVIDUAL_LEG_OF_A_MULTI_LEG_SECURITY
					
					//String idRolagem = execution.getSecondaryExecID().getValue();	
					
					//String secondaryExecID = execution.getSecondaryExecID().getValue();
					
					String crossID = execution.getCrossID().getValue();
					
					//int nTotalReports  = execution.getTotNumReports().getValue();
					
					int nTotalReports =  Integer.parseInt(execution.getField(new StringField(393)).getValue());
					
					System.out.println("total legs no EDS " + nTotalReports +  " crossID => " + crossID);
					
					trade.setLeg(new ArrayList<Leg>());
					
					trade.setCrossId(crossID);
					trade.setLegsTotal(nTotalReports);
					
					double price = execution.getLastPx().getValue();
					String sprice;
					
					if(price == Math.floor(price)) {
						sprice = String.format("%.0f", price);
					} else {
						sprice = String.valueOf(price); 
					}

					BigDecimal bd = new BigDecimal(sprice);
					
					
					trade.setBasePrice(bd.toString());
					trade.setNumberContracts((int) execution.getLastQty().getValue());
					trade.setMultiLegReportingType(String.valueOf(execution.getMultiLegReportingType().getValue()));
					trade.setTicker(execution.getSymbol().getValue());
					
//					System.out.println("------------ROLAGEM MULTI_LEG_SECURITY");
					
					System.out.println("------------MULTI_LEG_SECURITY Detected legs total -->> " + nTotalReports  );
					
				    
					
//					TotNoRelatedSym totNoRelatedSym = new TotNoRelatedSym();
//					
//					execution.getField(totNoRelatedSym);
			
					legsCounterMap.put(crossID, 0);
					
					
					System.out.println("tot reports em multi leg security " + nTotalReports);
					
					
					//trade.setMultiLegReportingType(String.valueOf(execution.getMultiLegReportingType().getValue()));
					
		
					mapaEDS.put(crossID, trade);
					
					System.out.println("gravando trade noo mapaEDS com crossID => " + crossID + " trade => " + trade);
					
					//return false;
					
				}
				

				
				
				if(execution.getMultiLegReportingType().getValue() == '2') { //INDIVIDUAL_LEG_OF_A_MULTI_LEG_SECURITY(2)
					
					System.out.println("------------INDIVIDUAL_LEG_OF_A_MULTI_LEG_SECURITY");
					
					String crossID = execution.getCrossID().getValue();
					
					Trade t = mapaEDS.get(crossID);
					
					System.out.println("Trade recuperado do mapaEDS " + t);
					System.out.println("Trade recebido pela função " + trade);
					
					int legs = legsCounterMap.get(crossID);
					
					legs++;
					
					legsCounterMap.put(crossID, legs);
					
					
					double price = execution.getLastPx().getValue();
					String sprice;
					
					if(price == Math.floor(price)) {
						sprice = String.format("%.0f", price);
					} else {
						sprice = String.valueOf(price); 
					}

					BigDecimal bd = new BigDecimal(sprice);
					
					//trade.setBasePrice(bd.toString());
					//trade.setNumberContracts((int) execution.getLastQty().getValue());
					//trade.setMultiLegReportingType(String.valueOf(execution.getMultiLegReportingType().getValue()));
					
					
					

					Leg leg = new Leg();
					//leg.setOrientation(trade.getOrientation());
					
					char side = execution.getSide().getValue();
					leg.setOrientation(side == '1' ? "B" : "S");
						
					leg.setPrice(bd.toString());
					leg.setNumberContracts((int) execution.getLastQty().getValue());
					leg.setTradeId(execution.getString(6032)); //UniqueTradeID
					leg.setTrade(trade);
					leg.setTicker(execution.getSymbol().getValue());
					leg.setRecordType("NW");
					
					leg.setCrossId(crossID);
					
					t.getLeg().add(leg);
					
					//t.getLegsWrapper().getLegs().add(leg);
					
					
					
					System.out.println("----------------->>>>  t.getLegsTotal => " + t.getLegsTotal() + " legs no trade => " + legs);
		
					if(t.getLegsTotal() == legs) {
						
						System.out.println("returning true");
						return true;
					}
					
					
					
				

					
					
					
					return false;
					
					
					
					
					
				}
				
				
				
				
			}catch(Exception e) {
				e.printStackTrace();
			}
			return false;
			
			
			
		}


	
	/*
	private synchronized void processJP(ExecutionReport execution) {
		
		System.out.println("ProcessJP in JPCentral ");
	
		try {
		
			boolean allDone = true;
		
			String codCliente = execution.getAccount().getValue();
		
			Trade trade = new Trade();
			trade.setStream(false);	
		
			Trader trader = new Trader();
			
			if(execution.isSetMultiLegReportingType()) {
				
				if(execution.getMultiLegReportingType().getValue() == '2') { 
					
					String idRolagem = execution.getSecondaryExecID().getValue();	
				
				
					trade = mapaRolagens.get(idRolagem);
					
					allDone = processRolagem(execution, trade);
					
					
					if(allDone)
						levRemoteAgent.addTrade(trade);
					
					return;
					
				}
				
			}
			
			
			
			trade.setCdCliente(codCliente); 
			
			
			Broker broker = new Broker();
			broker.setBrokerCode("746");
			broker.setBrokerName("LEV DTVM");
			trade.setBroker(broker);
			
			trade.setTicker(execution.getSymbol().getValue());
			trade.setRecordType("NW");
			trade.setNegotiationChannel("ELET");
			
			trade.setTradeId(execution.getString(6032));
			
			String dataRecebida =  execution.getTradeDate().getValue();
			
			String dataFormatada = dataRecebida.substring(0, 4) + "-" + dataRecebida.substring(4, 6) + "-" + dataRecebida.substring(6);
			
			trade.setDataPregao(dataFormatada);
			
			if(execution.getTradingSessionID().getValue().equalsIgnoreCase("1")) //REGULAR_DAY_SESSION_PHASES
				trade.setAfterHours(false);
			else
				if(execution.getTradingSessionID().getValue().equalsIgnoreCase("6")) //NON_REGULAR_SESSION
					trade.setAfterHours(true);
			
			trade.setNumberContracts((int) execution.getLastQty().getValue());
			
			
			double price = execution.getLastPx().getValue();
			String sprice;
			
			if(price == Math.floor(price)) {
				sprice = String.format("%.0f", price);
			} else {
				sprice = String.valueOf(price); 
			}

			BigDecimal bd = new BigDecimal(sprice);
			
			trade.setPrice(bd.toString());
						

			//trade.setTransactTime(execution.getTransactTime().getValue());
			
			LocalDateTime localDateTime = execution.getTransactTime().getValue();
			Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
			trade.setTransactTime(date);
			
	
			if (execution.isSetField(NoContraBrokers.FIELD)) {
				
				quickfix.fix44.ExecutionReport.NoContraBrokers contraBrokerGroup = new quickfix.fix44.ExecutionReport.NoContraBrokers();
				
				execution.getGroup(1, contraBrokerGroup); 
		           
		        String contraBrokerId = contraBrokerGroup.getString(quickfix.field.ContraBroker.FIELD);
		       
		        trade.setContraparte(Integer.parseInt(contraBrokerId));

			}
			
			char side = execution.getSide().getValue();
			if(side == '1') {
				trade.setOrientation("B");
				
				
				Buyer buyer = new Buyer();
				buyer.setBuyerCode(trade.getCdCliente());
				buyer.setBuyerName(jpMap.get(trade.getCdCliente()));
				
				trade.setBuyer(buyer);
				
				
				Seller seller = new Seller();
				seller.setSellerCode(String.valueOf(trade.getContraparte()));
				seller.setSellerName(corretoras.get(trade.getContraparte()));
				
				trade.setSeller(seller);
				
				
				
			
				
			}
				
			else
				if(side == '2') {
					trade.setOrientation("S");
					

					
					Seller seller = new Seller();
					seller.setSellerCode(trade.getCdCliente());
					seller.setSellerName(jpMap.get(trade.getCdCliente()));
					
					trade.setSeller(seller);
					
					
					Buyer buyer = new Buyer();
					buyer.setBuyerCode(String.valueOf(trade.getContraparte()));
					buyer.setBuyerName(corretoras.get(trade.getContraparte()));
					
					trade.setBuyer(buyer);

					
				}
			
			
			if (execution.isSetField(NoPartyIDs.FIELD)) {
				
				Dma dma = new Dma();				
				
				dma.setDmaTradeId(execution.getExecID().getValue());

				int noPartyIDs = execution.getInt(NoPartyIDs.FIELD);
				Parties.NoPartyIDs group = new Parties.NoPartyIDs();

				for (int i = 1; i <= noPartyIDs; i++) {
					execution.getGroup(i, group);
					String partyID = group.getString(PartyID.FIELD);
					int partyRole = group.getInt(PartyRole.FIELD);
					
					char partyIDSource = group.getChar(PartyIDSource.FIELD);
					if (partyIDSource == 'D') { 

						switch (partyRole) {
						
						case 5: //investor_id
							
							trader.setTraderCode(partyID);
							
							trader.setTraderName(tradersMap.get(partyID));
							
							trade.setTrader(trader);
							
							trade.setStream(true);
							
							break;
						
						case 36: //ENTERING_TRADER
							
							dma.setDmaTrader(partyID); 

							break;
						
						case 54://SENDER_LOCATION // dma-source
							
							dma.setDmaSource(partyID); 
							
							break;
							
						default:
							break;
						}

					}

				}
				
				trade.setDma(dma);
			}
		
		

		if(execution.isSetMultiLegReportingType()) {
			
			allDone = processRolagem(execution, trade);
			
		}
		
		
		
	  if(allDone)
			levRemoteAgent.addTrade(trade); 
		
		
		
	}catch(Exception e) {
		e.printStackTrace();
	}
	
}

*/
	
	
	
	


	
	/*

	public synchronized boolean processRolagem(ExecutionReport execution, Trade trade) {
	
		try {
		
		
		
			if(execution.getMultiLegReportingType().getValue() == '3') { //MULTI_LEG_SECURITY MsgSeqNum=10730 // 2 = INDIVIDUAL_LEG_OF_A_MULTI_LEG_SECURITY
			
				String idRolagem = execution.getSecondaryExecID().getValue();	
				mapaRolagens.put(idRolagem, trade);
				return false;
		
			
			}
		

		
		
			if(execution.getMultiLegReportingType().getValue() == '2') { 
			 
				String idRolagem = execution.getSecondaryExecID().getValue();	
			
			
				Trade t = mapaRolagens.get(idRolagem);
			
				if(t.getOrientation().equalsIgnoreCase("B") && execution.getSide().getValue() == '2') {
				
				
					double price = execution.getLastPx().getValue();
					String sprice;
				
					if(price == Math.floor(price)) {
						sprice = String.format("%.0f", price);
					} else {
						sprice = String.valueOf(price); 
					}

					BigDecimal bd = new BigDecimal(sprice);
				
					trade.setBasePrice(bd.toString());
				
				
					return true;
				
			}
			
			

			if(t.getOrientation().equalsIgnoreCase("S") && execution.getSide().getValue() == '1') {
				
				double price = execution.getLastPx().getValue();
				String sprice;
				
				if(price == Math.floor(price)) {
					sprice = String.format("%.0f", price);
				} else {
					sprice = String.valueOf(price); 
				}

				BigDecimal bd = new BigDecimal(sprice);
				
				trade.setBasePrice(bd.toString());
			
				
				return true;
				
			}
			
			
			return false;	
			
		}
		
		
		
		
	}catch(Exception e) {
		e.printStackTrace();
	}
	
	return false;
	
	
	
}

*/


	@Override
	public void updateExecution(ExecutionReport execution) {
		
		try {
			
			String codCliente = execution.getAccount().getValue();
			
			//System.out.println("procesing trade cliente codigo " + codCliente);
			
			String symbolStart = execution.getSymbol().getValue().substring(0, 2);
			
			if(symbolStart.equalsIgnoreCase("TT") || symbolStart.equalsIgnoreCase("TF")) return;
			
			int codClOr = Integer.parseInt(codCliente);
			
			if(codClOr == 278 || codClOr == 286 || codClOr == 287 || codClOr == 288) {
				if(execution.getOrdStatus().getValue() == '1' || execution.getOrdStatus().getValue() == '2') 
					processJP(execution); 
			}
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		
		
		
	}
	
	
	public synchronized void processJP(ExecutionReport execution) {
		
		try {
			
			
			boolean allDone = true;
			
			String codCliente = execution.getAccount().getValue();
			
//			String codTeste = execution.getSymbol().getValue().substring(0, 2);
//			
//			System.out.println("codTeste ->> " + codTeste);
			
//			if(!codTeste.equalsIgnoreCase("DI")) {
//				return;
//			}
			
			//codCliente = "288";
			
			//System.out.println("processJP trade cliente codigo " + codCliente);
			
			
			//System.out.println("negocio morgan");
		
			System.out.println(execution);
			
			
			//cliente 278, 286 ou 288
			
			
			
		
			
			Trade trade = new Trade();
			trade.setStream(false);	
			
			
			
			
			
				
				
				//Trade trade = new Trade();
				
				if(execution.isSetMultiLegReportingType()) {
					
					
					if(execution.getMultiLegReportingType().getValue() == '3' ) { 
						
						
						
						
					
						processLegs(execution, trade);
						
					}


					
					if(execution.getMultiLegReportingType().getValue() == '2' ) { 
						
						//String secondaryExecID = execution.getSecondaryExecID().getValue();	
					
					
						//trade = mapaEDS.get(secondaryExecID);
						
						
						String crossID = execution.getCrossID().getValue();
						
						trade = mapaEDS.get(crossID);
						
					
						allDone = processLegs(execution, trade);
						
						
						if(allDone)
							levRemoteAgent.addTrade(trade);
						
						return;
						
					}
					
				}
				
				

				
				
				
				trade.setCdCliente(codCliente); //--voltar isso depois do teste do JP
				
				
				//broker
				Broker broker = new Broker();
				broker.setBrokerCode("746");
				broker.setBrokerName("LEV DTVM");
				trade.setBroker(broker);
				
				
				trade.setTicker(execution.getSymbol().getValue());
				trade.setRecordType("NW");
				trade.setNegotiationChannel("ELET");
				
			
				
				
				trade.setTradeId(execution.getString(6032)); //UniqueTradeID
				
				
				
				////////////////////////////////////////////////////////////////////////////
				String dataRecebida =  execution.getTradeDate().getValue();
				
				String dataFormatada = dataRecebida.substring(0, 4) + "-" + dataRecebida.substring(4, 6) + "-" + dataRecebida.substring(6);
				
				trade.setDataPregao(dataFormatada);
				///////////////////////////////////////////////////////////////////////////////
		        
				
				
				if(execution.getTradingSessionID().getValue().equalsIgnoreCase("1")) //REGULAR_DAY_SESSION_PHASES
					trade.setAfterHours(false);
				else
					if(execution.getTradingSessionID().getValue().equalsIgnoreCase("6")) //NON_REGULAR_SESSION
						trade.setAfterHours(true);
				
				
				
				
				trade.setNumberContracts((int) execution.getLastQty().getValue());
				
			
				
				
			
				
				
				
				
				double price = execution.getLastPx().getValue();
				String sprice;
				
				if(price == Math.floor(price)) {
					sprice = String.format("%.0f", price);
				} else {
					sprice = String.valueOf(price); 
				}

				BigDecimal bd = new BigDecimal(sprice);
				
				trade.setPrice(bd.toString());
				
				
				
				
				System.out.println("Price in trade: " + trade.getPrice());
				
				System.out.println("Price in FIX as String " + String.valueOf(execution.getLastPx().getValue()));
				
				System.out.println("Price using BigDecimal.valueOf " + BigDecimal.valueOf(execution.getLastPx().getValue()));
				
				
				
				
				
				
//				ZoneId knownZoneId = ZoneId.of("America/Sao_Paulo");
//				trade.setTransactTime(execution.getTransactTime().getValue().toInstant().atZone(knownZoneId) .toOffsetDateTime());
				
				System.out.println("time := " + execution.getTransactTime().getValue());
				
				LocalDateTime localDateTime = execution.getTransactTime().getValue();
				
				Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()); ///tranformacao por versoes diferentes do FIX
				
				trade.setTransactTime(date);
				
				
				
				//execution.getTransactTime().getValue())
				//
	           

				// execution.getNoPartyIDs().getValue();

				// PartyIDSource 447 CHAR
				// PartyID 448 STRING
				// PartyRole 452 INT
				
				if (execution.isSetField(NoContraBrokers.FIELD)) {
					
					int noContraBrokers = execution.getInt(NoContraBrokers.FIELD);
					quickfix.fix44.ExecutionReport.NoContraBrokers contraBrokerGroup = new quickfix.fix44.ExecutionReport.NoContraBrokers();
					
					execution.getGroup(1, contraBrokerGroup); //assmindo que s� ter� um contra broker
			           
			        String contraBrokerId = contraBrokerGroup.getString(quickfix.field.ContraBroker.FIELD);
			          
			            
			        System.out.println("Contra Broker ID: " + contraBrokerId);
			        
			        trade.setContraparte(Integer.parseInt(contraBrokerId));

					

					
				}
				
				char side = execution.getSide().getValue();
				if(side == '1') {
					trade.setOrientation("B");
					

					
					Buyer buyer = new Buyer();
					buyer.setBuyerCode(trade.getCdCliente());
					buyer.setBuyerName(jpMap.get(trade.getCdCliente()));
					
					trade.setBuyer(buyer);
					
					
					Seller seller = new Seller();
					seller.setSellerCode(String.valueOf(trade.getContraparte()));
					seller.setSellerName(corretoras.get(trade.getContraparte()));
					
					trade.setSeller(seller);
					
					
					
				
					
				}
					
				else
					if(side == '2') {
						trade.setOrientation("S");
						

						
						Seller seller = new Seller();
						seller.setSellerCode(trade.getCdCliente());
						seller.setSellerName(jpMap.get(trade.getCdCliente()));
						
						trade.setSeller(seller);
						
						
						Buyer buyer = new Buyer();
						buyer.setBuyerCode(String.valueOf(trade.getContraparte()));
						buyer.setBuyerName(corretoras.get(trade.getContraparte()));
						
						trade.setBuyer(buyer);
						
						
						
						
					}
				

				
				

				if (execution.isSetField(NoPartyIDs.FIELD)) {
					
					Dma dma = new Dma();
					
//					dma.setDmaTradeId("381130");//trade.setDmaTradeId(execution.getExecID().getValue()); //field 17
//					dma.setDmaTrader("HPESSOA"); //dma-trader --ENTERING_TRADER
//					dma.setDmaSource("DMABLKTF");//SENDER_LOCATION
					
					
					
					
					//trade.setDmaTradeId(execution.getExecID().getValue()); //trade-id --n�o sei se est� certo
					dma.setDmaTradeId(execution.getExecID().getValue());

					int noPartyIDs = execution.getInt(NoPartyIDs.FIELD);
					Parties.NoPartyIDs group = new Parties.NoPartyIDs();

					for (int i = 1; i <= noPartyIDs; i++) {
						execution.getGroup(i, group);
						String partyID = group.getString(PartyID.FIELD);
						int partyRole = group.getInt(PartyRole.FIELD);


						System.out.println("Party Role: " + partyRole + " Party ID: " + partyID);
						
						char partyIDSource = group.getChar(PartyIDSource.FIELD);
						if (partyIDSource == 'D') { // PROPRIETARY_CUSTOM_CODE
							
							
							

							switch (partyRole) {
							
							
							
							
//							case 5: //investor_id //irrelevante para o JP
//								
//								trader.setTraderCode(partyID);
//							
//								trader.setTraderName(tradersMap.get(partyID));
//								
//								trade.setTrader(trader);
//								
//								trade.setStream(false);
//								
//								
//
//
//								
//								break;
							
							case 36: //ENTERING_TRADER
								//trade.setDmaTrader(partyID); //dma-trader
								
								
								
								
								dma.setDmaTrader(partyID); 
								
								String dmaTraderCode = partyID; //IO77649
								String traderCode = dmaMap.get(dmaTraderCode); //GC746100
								
								
								
								
								
								
								if(traderCode != null) {
									
									
									String traderIdentification = tradersMap.get(traderCode); //Guilherme Contato
									
									
									Trader trader = new Trader();
									trader.setTraderCode(traderCode); //"CK746103", "César Kenzo", 
									trader.setTraderName(traderIdentification);
									
									trade.setTrader(trader);

									trade.setStream(true);
									
								}
								
								
								
								
								
								
								//dma.setDmaTrader("DCTEST");
								
								
								break;
							
							case 54://SENDER_LOCATION // dma-source
								//trade.setDmaSource(partyID);
								
								dma.setDmaSource(partyID); 
								
								//dma.setDmaSource("PUMA");
						
								break;
								
							
								

								
							default:
								break;
							}

						}

					}
					
					trade.setDma(dma);
				}
			
				
			
			
			
		
			
			
			

			if(execution.isSetMultiLegReportingType()) {
				
				
				allDone = processLegs(execution, trade);
				
				
				String crossID = execution.getCrossID().getValue();
				
				Trade edsTrade = mapaEDS.get(crossID);
				
				
				//System.out.println(allDone);
				
				 if(allDone) {
					  
					  
					  
					  levRemoteAgent.addTrade(edsTrade); // abrir isso novamente para salvar os trades no banco de dados
					  
					  System.out.println("TradesSubscriber allDone persisting edsTrade  " + edsTrade);
					  
					  return;
				  }
				
			
				
			}
			
			
			
		  if(allDone) {
			  
			  
			  
			  levRemoteAgent.addTrade(trade); // abrir isso novamente para salvar os trades no banco de dados
			  
			  System.out.println("TradesSubscriber allDone persisting trade  " + trade);
		  }

				
			
			
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		
	}


	@Override
	public void updateReject(OrderCancelReject cancelReject) {
		// TODO Auto-generated method stub
		
	}




}
