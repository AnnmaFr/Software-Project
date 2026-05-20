const functions = require('firebase-functions');
const admin = require('firebase-admin');

//Still haven't figured out cors mechanics tbh
const cors = require('cors')({origin: true});

app = admin.initializeApp();

const db = admin.firestore();

const fs = require('fs-extra');

const {Storage} = require('@google-cloud/storage');

// Instantiate a storage client
const gcs = new Storage();

const path = require('path');
const os = require('os');

var json2csv = require('json2csv');

//Retrieve the last known position of a given user id from the db
async function getUserPos(Id){
	const userData = await db.collection("Users").doc(Id).get();
	const relevantData = {
		pos: userData.data().lastPos,
		date: userData.data().posAge
	};
	
	return relevantData;
}

exports.calculateDistance = functions.https.onCall((data, context) => {
			
	//Split companions from user position
	//date should look like: "CompID1 CompID2;lat lon"
	const split = data.split(";");
	
	const companions = split[0];
	
	console.log(split);
	
	//get single companionIds
	const splittedCompanions = companions.split(" ");
	
	//These are lat and lon of the current user
	const data2 = split[1];
	
	const stuff = data2.split(" ");
	
	//Main user
	var lat2 = parseFloat(stuff[0]); 
	var lon2 = parseFloat(stuff[1]);
	
		
		const p = new Promise((resolve, reject) => {
			
			//Retrieve the pos of each companion 
			db.collection('Users').get().then(querySnapshot => {
					 
				var distances = "";
									
				splittedCompanions.forEach(function(companion) {
					
					querySnapshot.forEach(doc => {
						if(doc.id == companion){
							var userData = doc.data();
							
							var pos = userData.lastPos;
					
							//console.log(userData[0]);
							var d = 0;
							
							//console.log(pos);
							
							/*Second part is necessary, since there are cases, where the GPS method
							updates the db position value of a user (here companion) to that*/
							
							if(pos != "" && pos != "0.0 0.0"){
								const coordsCompanion = pos.split(" ");
								var lat1 = parseFloat(coordsCompanion[0]); 
								var lon1 = parseFloat(coordsCompanion[1]); 
								
								Number.prototype.toRad = function() {
									return this * Math.PI / 180;
								}

								//Distance calculated by Haversine formula
								var R = 6371; // km
								
								var x1 = lat2-lat1;
								var dLat = x1.toRad();  
								var x2 = lon2-lon1;
								var dLon = x2.toRad();  
								var a = Math.sin(dLat/2) * Math.sin(dLat/2) + 
												Math.cos(lat1.toRad()) * Math.cos(lat2.toRad()) * 
												Math.sin(dLon/2) * Math.sin(dLon/2);  
								var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
								//Dist in km
								d = R * c;
								//Dist in m
								d = d*1000;
								
							}else{
								// In case the distance can't be calculated the admin wanted a -1 in end CSV
								d = -1;
							}
							
							//Compile the distances to a string to be used in Input_Data, once the questionnaire is saved to db
							if(distances == ""){
								distances += d.toString();
							}else{
								distances += " " + d.toString();
							}
						}
					});			
				});
				
				console.log(distances);
				resolve(distances);
					
			}).catch(function(error) {
					console.log('Error retrieving info:', error);
					resolve(error);
			});
	});	
	
	return p
	
});

function randomIntFromInterval(min, max) { // min and max included 
  return Math.floor(Math.random() * (max - min + 1) + min);
}

function randomDate(from, to) {
  
  const test = new Date();
  const rDate = new Date(test + 120*60000);
  rDate.setDate(rDate.getDate() + 1);
			
  
  var hour = randomIntFromInterval(from.getHours(), to.getHours());
  
  /* The Problem here is that when we are looking at the limit of the intervalls, then our values must be restricted
  like for example, when our upper bound is 10:30 pm, then our minutes can only be between 0 and 30 if hours is set to 10.*/
  
  if(hour == to.getHours() && hour == from.getHours()){
	  var minute = randomIntFromInterval(from.getMinutes(), to.getMinutes());
  }
  else if(hour == to.getHours() ){
	  var minute = randomIntFromInterval(0, to.getMinutes());
  }else if(hour == from.getHours() ){
	  var minute = randomIntFromInterval(from.getMinutes(), 59);
  }else{
	  var minute = randomIntFromInterval(0, 59);
  }
  
  console.log("Hour:" + hour + " " + from.getHours() + " " + to.getHours());
  
  console.log("Minute:" + minute);
  
  rDate.setHours(hour);
  rDate.setMinutes(minute);
  return rDate;
}

//calculates the difference of two dates in minutes. Careful, can give negative values
function diff_minutes(dt2, dt1) 
 {

  var diff =(dt2.getTime() - dt1.getTime()) / 1000;
  diff /= 60;
  return Math.abs(Math.round(diff));
  
 }


async function getExperimentSettingsD(){
	const settings = await db.collection("Experiment_Settings").doc('Settings').get();
	
	return settings.data();
}

exports.updateNotificationTimes = functions.https.onRequest((request, response) => {
	
	//Get all relevant settings from db
	getExperimentSettingsD().then(function(settings) {
		
		const p = new Promise((resolve, reject) => {
			var Notification_Duration_AM_Start = settings.Notification_Duration_AM_Start;
			var Notification_Duration_AM_End = settings.Notification_Duration_AM_End;
			
			//console.log("start " + Notification_Duration_AM_Start + " end " + Notification_Duration_AM_End);
			var Notification_Duration_PM_Start = settings.Notification_Duration_PM_Start;
			var Notification_Duration_PM_End = settings.Notification_Duration_PM_End;
			
			var Notification_Frequency_AM = settings.Notification_Frequency_AM;
			
			var Notification_Frequency_PM = settings.Notification_Frequency_PM;
			
			
			nAMStart = Notification_Duration_AM_Start.split(":");
			nAMEnd = Notification_Duration_AM_End.split(":");
			
			nPMStart = Notification_Duration_PM_Start.split(":");
			nPMEnd = Notification_Duration_PM_End.split(":");
			
			const today = new Date()
			
			//NOTIFICATION PERIOD 1 constants
			
			//Add two hours of time with that ugly addition, because timezone dynamics suck
			const tomorrow = new Date(today + 120*60000)
			tomorrow.setDate(tomorrow.getDate() + 1)
			
			//Remove prefixed 0es
			var res1 = nAMStart[0].replace(/0(\d)/i, "$1")
			var res2 = nAMEnd[0].replace(/0(\d)/i, "$1")
			
			tomorrow.setHours(res1)
			tomorrow.setMinutes(nAMStart[1])
			
			//Add two hours of time with that ugly addition, because timezone dynamics suck
			const tomorrow2 = new Date(today + 120*60000)
			tomorrow2.setDate(tomorrow2.getDate() + 1)
			tomorrow2.setHours(res2);
			tomorrow2.setMinutes(nAMEnd[1])
			
			
			//NOTIFICATION PERIOD 2 constants
			
			//Add two hours of time with that ugly addition, because timezone dynamics suck
			const tomorrow3 = new Date(today + 120*60000)
			tomorrow3.setDate(tomorrow3.getDate() + 1)
			
			//Remove prefixed 0es
			var res3 = nPMStart[0].replace(/0(\d)/i, "$1")
			var res4 = nPMEnd[0].replace(/0(\d)/i, "$1")
			
			tomorrow3.setHours(res3)
			tomorrow3.setMinutes(nPMStart[1])
			
			//Add two hours of time with that ugly addition, because timezone dynamics suck
			const tomorrow4 = new Date(today + 120*60000)
			tomorrow4.setDate(tomorrow4.getDate() + 1)
			tomorrow4.setHours(res4);
			tomorrow4.setMinutes(nPMEnd[1])
			
			
			//CALC DATES PERIOD 1
			
			/*In case the admin set a relatively short intervall compared to the amount of notifications in it
			  we will use this fixed function instead. Times 30 is to ensure the minimum time between Notifications*/
			  
			if(diff_minutes(tomorrow, tomorrow2) < (parseInt(Notification_Frequency_AM)*30 + 120)){
				var TheTimes = tomorrow.toString();
				
				//30*60000 adds 30 minutes worth of time
				var nextTime = new Date(tomorrow.getTime() + 30*60000);
				
				for(var i=0;i<parseInt(Notification_Frequency_AM);i++){
					
					TheTimes += ';' + nextTime.toString(); 
					//30*60000 adds 30 minutes worth of time
					nextTime = new Date(nextTime.getTime() + 30*60000);
				}
				
			}else{
				
				//This generates the random notification times, in case we have enough space to reliably put the notifications in
				
				
				var TheTimes = "";
				
				var t = [];
				
				for(var i=0;i<parseInt(Notification_Frequency_AM);i++){
					
					/*This tries to add a date to our set of dates, while ensuring that the newly added date
					doesn't violate the minimum distance of 30 minutes with any of the other dates in the set*/
					
					var x = true;
					while(x){
						date = randomDate(tomorrow, tomorrow2);
						console.log(date);
						
						if(t.length < 1){
							t.push(date);
							if(parseInt(Notification_Frequency_AM) == 1){
								x = false;
							}
							
						}else{
							var check = true;
							for (i = 0; i < t.length; i++) {
								
								console.log(diff_minutes(t[i], date));
								
								if(Math.abs(diff_minutes(t[i], date)) < 30){
									check = false;	
								}					
							}
							if(check){
								t.push(date);
								x = false;
							}
						}
						
					}
				}
				
				//Build the notification times string for the first period
				for (i = 0; i < t.length; i++) {
					
					if(i + 2 ==  t.length ){
						TheTimes += t[i].toString();
					}else{
						if(TheTimes == ""){
							TheTimes += t[i].toString();
						}
						else{
							TheTimes += ";" + t[i].toString();
						}
					}					
				}
			}
			
			//CALC DATES PERIOD 2
			
			/*In case the admin set a relatively short intervall compared to the amount of notifications in it
			  we will use this fixed function instead. Times 30 is to ensure the minimum time between Notifications*/
			  
			if(diff_minutes(tomorrow3, tomorrow4) < (parseInt(Notification_Frequency_PM)*30 + 120)){
				var TheTimes2 = tomorrow3.toString();
				
				//30*60000 adds 30 minutes worth of time
				var nextTime2 = new Date(tomorrow3.getTime() + 30*60000);
				
				console.log(parseInt(Notification_Frequency_PM));
				for(var i=0;i<parseInt(Notification_Frequency_PM);i++){
					
					TheTimes2 += ';' + nextTime2.toString();

					//30*60000 adds 30 minutes worth of time					
					nextTime2 = new Date(nextTime2.getTime() + 30*60000);
				}
				
			}else{
				
				//This generates the random notification times, in case we have enough space to reliably put the notifications in
				
				
				var TheTimes2 = "";
				
				var t2 = [];
				
				for(var i=0;i<parseInt(Notification_Frequency_PM);i++){
					
					/*This tries to add a date to our set of dates, while ensuring that the newly added date
					doesn't violate the minimum distance of 30 minutes with any of the other dates in the set*/
					
					var x2 = true;
					while(x2){
						date2 = randomDate(tomorrow3, tomorrow4);
						console.log(date2);
						
						if(t2.length < 1){
							console.log("Set first value");
							t2.push(date2);
							if(parseInt(Notification_Frequency_PM) == 1){
								x2 = false;
							}
							
						}else{
							var check2 = true;
							for (i = 0; i < t2.length; i++) {
								
								console.log(diff_minutes(t2[i], date2));
								
								if(Math.abs(diff_minutes(t2[i], date2)) < 30){
									check2 = false;	
								}					
							}
							if(check2){
								console.log("add next value");
								t2.push(date2);
								x2 = false;
							}
						}
						
					}
				}
				
				//Build the notification times string for the second period
				for (i = 0; i < t2.length; i++) {
					console.log(t2[i].toString());
					
					if(i + 2 ==  t2.length ){
						TheTimes2 += t2[i].toString();
					}else{
						if(TheTimes2 == ""){
							TheTimes2 += t2[i].toString();
						}
						else{
							TheTimes2 += ";" + t2[i].toString();
						}
					}
				}
			}
			
			
			//Combine both notification time periods
			var times = TheTimes + ";" + TheTimes2;
		
			//Upload to db
			db.collection('Experiment_Settings').doc('Settings').update({
			  Notification_Times: times
			}).then(function() {
				console.log('Successfully set new notification times for tomorrow.');
				resolve('success');
			})
			.catch(function(error) {
				console.log('Error setting new notification times for tomorrow:', error);
				resolve('failure');
			});
		});
		
		return p;
		
	}).then(results => {
		response.send("")
	}).catch(function(error) {
			console.log('Error retrieving info:', error);
			resolve('failure');
   	});	
});

async function updateArchivedTimeframe(data){
	const settingsArch = await db.collection("Experiment_Settings").doc('archived').get();
	var data = data.toString();
	console.log(data);
	var fields = data.split(',');
	
	
	const p = new Promise((resolve, reject) => {
						
		var number = settingsArch.data().current_max;
		
		number = parseInt(number) + 1;
		
		var name = 'Time' + number.toString();
		
		var ref = db.collection('Experiment_Settings').doc('archived');
		
		var input = fields[0] + ',' + fields[1];
		
		var setWithMerge = ref.set({
			[`${name}`]: input
		}, { merge: true });
		
		db.collection('Experiment_Settings').doc('archived').update({
		  current_max: number.toString()
		}).then(function() {
			console.log('Successfully updated archived time frames.');
			resolve('success');
	    })
	    .catch(function(error) {
			console.log('Error updating archived time frames:', error);
			resolve('failure');
   	    });	
		
		return 'success';
	})
	
	return p;
}

exports.createCSV = functions.firestore
    .document('reports/{reportId}')
    .onCreate((snap, context) => {

        // Step 1. Set main variables
		
		console.log(snap);
		
		console.log(context);
		console.log(snap.data());
		var timeframe = snap.data().timeframe;
		console.log(timeframe);
		
		timeframe = timeframe.split(',');
		console.log(timeframe[0]);
		console.log(timeframe[1]);
		
		
		updateArchivedTimeframe(timeframe);
		
        const reportId = context.params.reportId;
        const fileName = `reports/${reportId}.csv`;
        const tempFilePath = path.join(os.tmpdir(), fileName);
               
        // Reference report in Firestore
        const reportRef = db.collection('reports').doc(reportId)

        // Reference Storage Bucket
        const storage = gcs.bucket('gs://moodtrackerdb.appspot.com')

        //const parser = new Parser(opts);

        // Step 2. Query collection 
        return db.collection('Users')
                 .get() 
                 .then(querySnapshot => {
                    
                    /// Step 3. Creates CSV file from with orders collection
                    const users = []
					
					function campareDateStrings(date1, date2, date3){
						var p1 = date1.split('-');
						var p2 = date2.split('-');
						var p3 = date3.split('-');
						
						
						console.log(p2);
						var d1 = new Date(p1[0], p1[1], p1[2]);
						var d2 = new Date(p2[0], p2[1], p2[2]);
						var d3 = new Date(p3[0], p3[1], p3[2]);
						
						//debug help
						console.log(d1);
						console.log(d2);
						
						if(d1 <= d2 && d2 <= d3){
							return true;
						}
					}
					
                    // create array of users
                    querySnapshot.forEach(doc => {
						var data = doc.data()
						
						data["uID"] = doc.id;
						
						//Delet all fields we don't want to see in csv
						if(doc.data().hasOwnProperty('join_date')){
							data.join_date = (new Date((parseInt(doc.data().join_date._seconds)) * 1000)).toString();
						}
						
						if(doc.data().hasOwnProperty('FirstName')){
							delete data.FirstName
						}
						
						if(doc.data().hasOwnProperty('LastName')){
							delete data.LastName
						}
						
						if(doc.data().hasOwnProperty('TokenId')){
							delete data.TokenId
						}
						
						if(doc.data().hasOwnProperty('Companion_Code')){
							delete data.Companion_Code
						}
						
						if(doc.data().hasOwnProperty('Questionnaires')){
							delete data.Questionnaires
						}
						
						if(doc.data().hasOwnProperty('Nickname')){
							delete data.Nickname
						}
						
						if(doc.data().hasOwnProperty('lastPos')){
							delete data.lastPos
						}
						
						if(doc.data().hasOwnProperty('posAge')){
							delete data.posAge
						}
						
						if(doc.data().hasOwnProperty('Input_Data')){
							
							//set better formatting for the input data
							if(data.Input_Data != ""){
								var re = /(\d\d\d\d-\d\d-\d\d)/i;
								var string = data.Input_Data;
								
								data.Input_Data = '';
								
								string = string.split(';');
								
								console.log(string.toString());
								string.forEach((Input, value) => {
									if(Input != ""){
										
										var match = Input.match(re);
										
										if (match != null){
											if(campareDateStrings(timeframe[0], match[1], timeframe[1])){
											
											data.Input_Data += Input;
											}
										}
									}
								});
							}
						}
						
                        users.push( data )
                    });

                    return json2csv({data: users});
                 })
                .then(csv => {
                    // Step 4. Write the file to cloud function tmp storage
                    return fs.outputFile(tempFilePath, csv);
                })
                .then(() => {
                    // Step 5. Upload the file to Firebase cloud storage
                    return storage.upload(tempFilePath, { destination: fileName })
                })
                .then(file => {
                    // Step 6. Update status to complete in Firestore 

                    return reportRef.update({ status: 'complete' })
                })
                .catch(err => console.log(err) )

});

async function getCyleLength(){
	const settings = await db.collection("Experiment_Settings").doc('Settings').get();
	
    const Next_Experiment_Cycle = settings.data().Next_Experiment_Cycle;
	return Next_Experiment_Cycle;
}

exports.sendFriendDataNotifications = functions.https.onRequest((request, response) => {
	
    cors(request, response, () => {

	    getCyleLength().then(function(result) {
	   
		   admin.firestore()
		   .collection("Relations")
		   .get()
		   .then(function(querySnapshot) {

			   const promises = []; 
			   //iterate over every relation in the relations collection
			   querySnapshot.forEach(doc => {
				    
				    var old_date = new Date((parseInt(doc.data().nextNotificationDate._seconds)) * 1000);
					
					old_date.setHours(0, 0, 0, 0);
					
					var current_date = new Date();
					current_date.setHours(0, 0, 0, 0);
					
					//check whether a relation cycle has ended today and set the new notification date according to the next cyle length var
					if(old_date.getTime() == current_date.getTime() || old_date.getTime() < current_date.getTime()){
						Date.prototype.addDays = function(days) {
							var date = new Date(this.valueOf());
							date.setDate(date.getDate() + days);
							return date;
						}

						
						 const p = new Promise((resolve, reject) => {
							
							var date = new Date();
							db.collection('Relations').doc(doc.id).update({
							  nextNotificationDate: date.addDays(parseInt(result))
							}).then(function() {
								console.log('Successfully updated the notification time for the relation.');
								resolve('success');
							})
							.catch(function(error) {
								console.log('Error updating notification time for the relation.', error);
								resolve('failure');
							});	
						 });
						
						 //sets the time frame from which the users can see each other's data
						 const d = new Promise((resolve, reject) => {
							
							var date = new Date();
						
							db.collection('Relations').doc(doc.id).update({
							  dataAccess: date
							}).then(function() {
								console.log('Successfully updated the access date for the relation.');
								resolve('success');
							})
							.catch(function(error) {
								console.log('Error updating the access date for the relation.', error);
								resolve('failure');
							});	
						 });
						 
					  
					   const tokenId = doc.data().recipientTokenId;
					   const tokenId2 = doc.data().senderToken;
					   
					   //send a notification to both users 
					   if(tokenId != ""){
						   console.log(tokenId);
						   const notificationContent = {
							 notification: {
								title: "Companion data available!",
								body: "You can now access new Companion data in the Visualization!",
								icon: "default",
								sound : "default"
							 }
							};
							
							const a = new Promise((resolve, reject) => {
								admin.messaging().sendToDevice(tokenId, notificationContent)
								.then(function (response) {
									console.log("Successfully sent message:", response);
									
									resolve('success');
								})
								.catch(function (error) {
									console.log("Error sending message:", error);
									resolve('failure');
								});
							});
						
						  promises.push(a);
					   }
					   
					   if(tokenId2 != ""){
						   console.log(tokenId2);
						   const notificationContent = {
							 notification: {
								title: "Companion data available!",
								body: "You can now access new Companion data in the Visualization!",
								icon: "default",
								sound : "default"
							 }
							};
							
							const a = new Promise((resolve, reject) => {
								admin.messaging().sendToDevice(tokenId2, notificationContent)
								.then(function (response) {
									console.log("Successfully sent message:", response);
								
									resolve('success');
								})
								.catch(function (error) {
									console.log("Error sending message:", error);
									resolve('failure');
								});
							});
						
						  promises.push(a);
					   }
					   
					   promises.push(p);
					   promises.push(d);
					   
					}else{
						console.log("There is no need to send a notification for this relation");
					}
			  });
			  return Promise.all(promises);
		   })
		   .then(results => {
				response.send("")
		   })
		   .catch(error => {
			  console.log(error)
			  response.status(500).send(error)
		   });
		   
		   return result;
	    });	  
    });

});

async function getExperimentSettings(){
	var result = '';
	const snapshot = await db.collection('Experiment_Settings').get();
	snapshot.forEach((doc) => {
	  result += JSON.stringify(doc.data());
	  console.log(doc.id, '=>', doc.data());
	});
	return result;
}

function getAllUsers(){
	const p = new Promise((resolve, reject) => {
        admin.auth().listUsers(1000).then((response) => {
			var result = "";
			var testVar; 
            response.users.forEach(user => {
				
				testVar = user.toJSON();
				result += testVar["email"] + "," + testVar["uid"] + ";";
                console.log('user', user.toJSON());
            });
            resolve(result);
        });
    })
    return p;
}

async function getAllTimeframes(){
	const p = new Promise((resolve, reject) => {
		db.collection('Experiment_Settings').doc('archived').get().then((snapshot) => {
			var dat = snapshot.data();
			resolve(dat);
		});
	});
	
	return p;
}

function deleteUser(uid) {
	const p = new Promise((resolve, reject) => {
		admin.auth().deleteUser(uid)
	    .then(function() {
			console.log('Successfully deleted user');
			resolve('success');
	    })
	    .catch(function(error) {
			console.log('Error deleting user:', error);
			resolve('failure');
   	    });
    })
    return p;
}

async function generateReport(data){
	// this one's interesting. it generates an entry in the reports doc ond triggers the onCreate function that creates the CSV file in firestorage
	const p = new Promise((resolve, reject) => {
		db.collection('reports').add({
		  timeframe: data
		}).then(function(docRef) {
			console.log('Successfully generated report');
		
			resolve( docRef.id );
			
	    })
	    .catch(function(error) {
			console.log('Error generating report:', error);
			resolve('failure');
   	    });
	})
	
	return p;
}

async function updateConsentFormText(data){
	const p = new Promise((resolve, reject) => {
		
		var fields = data.split('|');
		
		
		var newVersion =  parseInt(fields[1]) + 1;
		var formString = 'FormV' + newVersion;
		
		var ref = db.collection('Experiment_Settings').doc('Consent_Forms');

		var setWithMerge = ref.set({
			[`${formString}`]: fields[0]
		}, { merge: true });
		
		db.collection('Experiment_Settings').doc('Consent_Forms').update({
		  Most_Recent: newVersion
		}).then(function() {
			console.log('Successfully updated experiment settings.');
			resolve('success');
	    })
	    .catch(function(error) {
			console.log('Error updating experiment settings:', error);
			resolve('failure');
   	    });	
	})
	return p;
}

async function updateExperimentSettings(data){
	
	// data should look like this: eNQam + ',' + eNQpm + ',' + eNSTam + ',' + eNETam + ',' + eNSTpm + ',' + eNETpm + ',' + NotMode + ',' + nECL
	
	const p = new Promise((resolve, reject) => {
		var fields = data.split(',');
		
		var check;
		
		if(fields[6] == 'true'){
			check = true;
		}else{
			check = false;
		}
		
		db.collection('Experiment_Settings').doc('Settings').update({
		  Notification_Frequency_AM: fields[0],
		  Notification_Frequency_PM: fields[1],
		  Notification_Duration_AM_Start: fields[2],
		  Notification_Duration_AM_End: fields[3],
		  Notification_Duration_PM_Start: fields[4],
		  Notification_Duration_PM_End: fields[5],
		  Synchronize: check,
		  Next_Experiment_Cycle: fields[7]
		}).then(function() {
			console.log('Successfully updated experiment settings.');
			resolve('success');
	    })
	    .catch(function(error) {
			console.log('Error updating experiment settings:', error);
			resolve('failure');
   	    });	
	})
	return p;
}

function listAllUsers2(email) {
	const p = new Promise((resolve, reject) => {
        admin.auth().getUserByEmail(email).then((response) => {
			var result = "";
			var testVar; 
			
			testVar = response.toJSON();
			result += testVar["email"] + "," + testVar["uid"] + ";";
            console.log('SingleUser', response.toJSON());
            resolve(result);
        }).catch(error =>{
			if (error.code === 'auth/user-not-found'){
				resolve('Not found');
			}else{
				resolve('Unknown');
			}
		});
    })
    return p; 
}

exports.test = functions.https.onCall((data, context) => {
        return getAllUsers().then(function(result) {
		  return result;
	    });	
});

exports.test2 = functions.https.onCall((data, context) => {
        return listAllUsers2(data).then(function(result) {
		  return result;
	    });	
});

exports.test3 = functions.https.onCall((data, context) => {
        return deleteUser(data).then(function(result) {
		  return result;
	    });	
});

exports.test4 = functions.https.onCall((data, context) => {
		var result = getExperimentSettings(); 
        return result;
});

exports.test5 = functions.https.onCall((data, context) => {
		var result = updateExperimentSettings(data); 
        return result;
});

exports.test6 = functions.https.onCall((data, context) => {
		var result = updateConsentFormText(data); 
        return result;
});

exports.test7 = functions.https.onCall((data, context) => {
		var result = generateReport(data); 
        return result;
});

exports.test8 = functions.https.onCall((data, context) => {
		var result = getAllTimeframes(); 
        return result;
});