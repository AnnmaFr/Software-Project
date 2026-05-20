//Config can be found in firebase console
const firebaseConfig = {
  apiKey: "AIzaSyCbPLUm6cZYNQq8QSKYQWcGRlBGmU_giy8",
  authDomain: "moodtrackerdb.firebaseapp.com",
  databaseURL: "https://moodtrackerdb.firebaseio.com",
  projectId: "moodtrackerdb",
  storageBucket: "moodtrackerdb.appspot.com",
  messagingSenderId: "358207820488",
  appId: "1:358207820488:web:c2c0b1fa17d21b2eb64bfd"
};


firebase.initializeApp(firebaseConfig);

var storage = firebase.storage();

firebase.auth().onAuthStateChanged(user => {
  if(user) {
	if( (window.location.href == "https://yourmoodtracker.web.app" || window.location.href == "https://yourmoodtracker.web.app/index.html" || window.location.href == "https://yourmoodtracker.web.app/") && window.location.href != "https://yourmoodtracker.web.app/home.html"){
		window.location = 'home.html'; //After successful login, user will be redirected to home.html
	}
  }else{
	  if( window.location.href != "https://yourmoodtracker.web.app" && window.location.href != "https://yourmoodtracker.web.app/index.html" && window.location.href != "https://yourmoodtracker.web.app/"){
		window.location = 'index.html'; //Authentification misshap
	}
  }
});

//This section contains the method calls of the firebase cloud functions

function getData() {
   return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test')().then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function getUserData(userID) {
   return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test2')(userID).then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function updateConsentFormTextCall(data){
	return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test6')(data).then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function getTimeframes(){
	return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test8')().then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function updateExperimentSettingsCall(data){
	return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test5')(data).then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function generateReportCall(data){
	return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test7')(data).then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function getExperimentSettings() {
   return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test4')().then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}

function deleteUserCall(userID) {
   return new Promise((resolve,reject)=>{
        firebase.functions().httpsCallable('test3')(userID).then(function(result) {
            resolve(result)
        }).catch(function(err){
            reject(err)
        });
   })
}


function cleanClassNav(){
	
	/*This is for navigation and allows us to keep track
	of where we are in the menu, by setting different colors*/
	
	var n1 = document.getElementById("HomeButton");
	var n2 = document.getElementById("UserListButton");
	var n3 = document.getElementById("ExperimentSettingsButton");
	var n4 = document.getElementById("VisualizationButton");
	var n5 = document.getElementById("DownloadButton");
	var n6 = document.getElementById("ChangeAdminPwButton");
	n1.classList.remove("active");
	n2.classList.remove("active");
	n3.classList.remove("active");
	n5.classList.remove("active");
	n6.classList.remove("active");
}

async function deleteUser(userID){
	//for the fast and randomly clicking folks (includes me)
    var r = confirm("Are you sure about deleting user " + userID + "?");
	
    if (r == true) {
        var x = await deleteUserCall(userID).then(function(result) {
			return result;
		});
		
		var dataString = JSON.stringify(x['data']);
		
		//get rid of annoying chars
		dataString = dataString.replace(/"/g, "");
		
		if(dataString == 'success'){
			alert("Selected user has been deleted successfully");
			//refresh to show that user has been deleted
			loadUserList();
		}else{
			alert("An error occurred during deletion. Please try again later.");
		}
    }
}

async function getUserByEmail(userID){
	
	 var userData = await getUserData(userID).then(function(result) {
		return result;
	});
	
	var dataString = JSON.stringify(userData['data']);
	
	//get rid of annoying chars
	dataString = dataString.replace(/"/g, "");
	dataString = dataString.replace(/;/g, "");
	
	return dataString;
}

async function updateConsentFormText(){
	
	var r = confirm("Are you sure about changing the consent form?");
	
    if (r == true) {
		
		//setup spinnin' loader
		var load = document.getElementById("loader");
		load.innerHTML = '<div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div>';
		
		//get field entries
		var eCFT = document.getElementById("eCFT").value;
		var version = document.getElementById("ConsentFormVersion").innerHTML;
		
		if(eCFT.contains("|")){
			alert("The text mustn't contain the illegal character | . Please remove it and try uploading the changes again.");
		}else{
			//Substring delimiter that is unlikely to be found in normal text.
			var data = 	eCFT + '#|' + version;
			
			var newValues = await updateConsentFormTextCall(data).then(function(result) {
				
				return result;
			});
			
			var dataString = JSON.stringify(newValues['data']);
			
			//get rid of annoying chars that might break db
			dataString = dataString.replace(/"/g, "");
			dataString = dataString.replace(/;/g, "");
			
			//Remove old settings while loading the new ones again
			load.innerHTML = '';
			
			if(dataString == 'success'){
				alert('Consent form updated successfully!');
				loadExperimentSettings();
			}else{
				alert('There has been an error updating the consent form text. Please try again later.');
			}
		}
		
		
	}
}

async function updateExperimentSettings(){
	
	//get enterd values from fields
	var eNQam = document.getElementById("eNQam").value;
	var eNQpm = document.getElementById("eNQpm").value;
	var eNSTam = document.getElementById("eNSTam").value;
	var eNETam = document.getElementById("eNETam").value;
	var eNSTpm = document.getElementById("eNSTpm").value;
	var eNETpm = document.getElementById("eNETpm").value;
	var NotMode = document.getElementById("NotMode").checked;
	var nECL = document.getElementById("nECL").value;
	var eCFT = document.getElementById("eCFT").value;
	
	
	var num1 = parseInt(eNQam);
	var num2 = parseInt(eNQpm);
	//start of am notifs
	var s1 = eNSTam.split(":");
	
	//remove prefixed 0es
	
	if(s1[0] == '' || s1[1] == ''){
			alert('Please enter a valid time frame for period 1.');
			return false;
	}
		
	var c1 = parseInt(s1[0].replace(/0(\d)/g, "$1"));
	var c2 = parseInt(s1[1].replace(/0(\d)/g, "$1"));
	
	//end of am notifs
	var s2 = eNETam.split(":");
	
	if(s2[0] == '' || s2[1] == ''){
			alert('Please enter a valid time frame for period 2.');
			return false;
	}
	
	//remove prefixed 0es
	var c3 = parseInt(s2[0].replace(/0(\d)/g, "$1"));
	var c4 = parseInt(s2[1].replace(/0(\d)/g, "$1"));
	
	// Check if the timeframe that admin set is actually valid or not
	if(c1 == c3){
		if(c2 > c4){
			alert("The start of period 1 cannot be set after the end of it");
			return;
		}
	}
	
	if(c1 > c3){
		alert("The start of period 1 cannot be set after the end of it");
		return;
	}
	
	var t1;
	
	if(c1 == c3){
		t1 = c2 - c4;
	}else{
		if(c2 > c4){
			var m1 = 60 - c2 + c4;
			t1 = (c3-1 - c1) * 60 + m1;
		}else{
			var m1 = c4 - c2;
			t1 = (c3 - c1) * 60 + m1;
		}
	}
	
	if(Math.floor(t1/30) < num1){
		alert("There is not enough time for that many notifications in the specified time frame (Peroid 1).");
		return;
	}
		

	//start of pm notifs
	s1 = eNSTpm.split(":");
		
	//remove prefixed 0es
	c1 = s1[0].replace(/0(\d)/g, "$1");
	c2 = s1[1].replace(/0(\d)/g, "$1");
		
	//end of am notifs
	s2 = eNETpm.split(":");
		
	//remove prefixed 0es
	c3 = s2[0].replace(/0(\d)/g, "$1");
	c4 = s2[1].replace(/0(\d)/g, "$1");
		
	// Check if the timeframe that admin set is actually valid or not
	if(c1 == c3){
		if(c2 > c4){
			alert("The start of period 2 cannot be set after the end of it");
			return;
		}
	}
	
	if(c1 > c3){
		alert("The start of period 2 cannot be set after the end of it");
		return;
	}
	
	var t1;
	
	if(c1 == c3){
		t1 = c2 - c4;
	}else{
		if(c2 > c4){
			var m1 = 60 - c2 + c4;
			t1 = (c3-1 - c1) * 60 + m1;
		}else{
			var m1 = c4 - c2;
			t1 = (c3 - c1) * 60 + m1;
		}
	}
	
	if(Math.floor(t1/30) < num2){
		alert("There is not enough time for that many notifications in the specified time frame (Period 2).");
		return;
	}
	
	//being here? That means that the entered time frames are valid and are long enough to accommodate the selected amount of notifications
	
	//Settin' the spinnin' loader
	var load = document.getElementById("loader");
		load.innerHTML = '<div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div>';
	
	//Concatenate data string for cloud function call	
	var data = eNQam + ',' + eNQpm + ',' + eNSTam + ',' + eNETam + ',' + eNSTpm + ',' + eNETpm + ',' + NotMode + ',' + nECL;
	
	 var resp = await updateExperimentSettingsCall(data).then(function(result) {
		return result;
	});
	
	var dataString = JSON.stringify(resp['data']);
	
	dataString = dataString.replace(/"/g, "");
	dataString = dataString.replace(/;/g, "");
	
	//Don't display settings, while new ones are loaded from db
	load.innerHTML = '';
	
	if(dataString == 'success'){
		alert('Settings updated successfully!');
		loadExperimentSettings();
	}else{
		alert('There has been an error updating the settings. Please try again later.');
	}
}

async function searchUser(){
	
	var userTable = document.getElementById("userTable");
	
	//get search key word
	var searchEmail = document.getElementById("userN").value;
	
	//Regex for validating email
	var re = /^\S+@\S+\.\S+$/;

	if(re.test(searchEmail)){
		userTable.innerHTML = '<div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div>';
		var data = await getUserByEmail(searchEmail);
		if(data == 'Not found'){
			userTable.innerHTML = '';
			alert('There is no user with the specified e-mail address.');
			loadUserList();
		}else if(data == 'Unknown'){
			userTable.innerHTML = '';
			alert('An unknown error occurred. Please try again later.');
			loadUserList();
		}else{
			var dataRes = data.split(",");
			//set table with search result
			userTable.innerHTML = "";
			userTable.innerHTML = "<table id=\"userListSearchTable\"><tr><th>Entry</th><th>User e-mail address</th><th>User id</th><th>Actions</th></tr><tr><td>0</td><td>" + dataRes[0] + "</td><td>" + dataRes[1] + "</td><td><button onclick='deleteUser(\"" + dataRes[1] + "\")' class='delUserButton'>Delete User</button></td></tr></table>";
		}
		
	}else{
		alert('Please enter a valid e-mail address first.');
	}
	
}

async function loadUserList(){
	
	cleanClassNav();
	var n2 = document.getElementById("UserListButton");
	n2.classList.add("active");
	
	var pageContentElement = document.getElementById("pageContent");
    	
	pageContentElement.innerHTML = '<h2>Moodtracker user list</h2>\n<label for="userN">Search a user by their e-mail address:</label><input type="text" id="userN" name="userN"><button onclick="searchUser()">Search!</button><button onclick="loadUserList()">Reset Search</button><div id="userTable"><div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div></div>';
	
	var userData = await getData().then(function(result) {
		return result;
	});
	var dataString = JSON.stringify(userData['data']);
	var userTable = document.getElementById("userTable");
	
	//get rid of annoying chars
	dataString = dataString.replace(/"/g, "");

	var users = dataString.split(";");
	
	//Tableheader
	var userListTable = '<table id="userListTable"><tr><th>Entry</th><th>User e-mail address</th><th>User id</th><th>Actions</th></tr>';
	users.forEach ((user, index) => {
		if(user != ""){
			//add user enries to table
			var entires = user.split(',');
			var test = "'" + entires[1] + "'";
			userListTable += "<tr><td>" + index + "</td><td>" + entires[0] + "</td><td>" + entires[1] + "</td><td><button onclick='deleteUser(\"" + entires[1] + "\")' class='delUserButton'>Delete User</button></td></tr>";
		}
	});
		
	userListTable += "</table>";
	userTable.innerHTML = userListTable;
}

function loadHome(){
	cleanClassNav();
	var n1 = document.getElementById("HomeButton");
	n1.classList.add("active");
	
	//just some boring text, sorry we severely lack time
	var pageContentElement = document.getElementById("pageContent");
    pageContentElement.innerHTML = '<p>This is the web interface for the mood tracker app software projekt 2020.<br>The contributers are: Alex Frings, Paul Vahlenkamp, Diana Ficano, Anna-Maria Fritschle and Michael Stroh.<br> You can find all the admin functions in the menu displayed at the top of the page.</p>';
	
}

async function loadExperimentSettings(){
	cleanClassNav();
	var n3 = document.getElementById("ExperimentSettingsButton");
	n3.classList.add("active");
		
	var pageContentElement = document.getElementById("pageContent");
	
	//setup da spinner
	pageContentElement.innerHTML = '<div id="pageContent"><div id="experimentSettingsWrapper"><h2>Experiment Settings</h2><div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div></div></div>';
	
	var settings = await getExperimentSettings();
	
	var dataString = JSON.stringify(settings['data']);
	
	//replace annoying part of json
	dataString = dataString.replace(/"/g, "");
	
	dataString = dataString.replace(/\\/g, "");
	
	//match the right data to right variable
	var re1 = /Notification_Frequency_AM:(\d*)/i;
	var match1 = dataString.match(re1);
	var Notification_Frequency_AM = match1[1];
		
	var re2 = /Notification_Frequency_PM:(\d*)/i;
	var match2 = dataString.match(re2);
	var Notification_Frequency_PM = match2[1];
	
	var re3 = /Notification_Duration_AM_Start:(\d*:\d*)*/i;
	var match3 = dataString.match(re3);
	var Notification_Duration_AM_Start = match3[1];
	
	var re4 = /Notification_Duration_AM_End:(\d*:\d*)*/i;
	var match4 = dataString.match(re4);
	var Notification_Duration_AM_End = match4[1];
	
	var re5 = /Notification_Duration_PM_Start:(\d*:\d*)*/i;
	var match5 = dataString.match(re5);
	var Notification_Duration_PM_Start = match5[1];
	
	var re6 = /Notification_Duration_PM_End:(\d*:\d*)*/i;
	var match6 = dataString.match(re6);
	var Notification_Duration_PM_End = match6[1];
	
	var re8 = /Synchronize:(\w*)/i;
	var match8 = dataString.match(re8);
	var Synchronize = match8[1];
	
	if(Synchronize == 'true'){
		Synchronize = 'checked';
	}else{
		Synchronize = '';
	}
	
	var re10 = /Next_Experiment_Cycle:(\d*)/i;
	var match10 = dataString.match(re10);
	var Next_Experiment_Cycle = match10[1];
	
	var re12 = /Most_Recent:(\d*)/i;
	var match12 = dataString.match(re12);
	var ConsentFormVersion = match12[1];
	
	var re11 = new RegExp(`FormV${ConsentFormVersion}:([^#]*)#`, "ig"); //ig;
	var match11 = dataString.match(re11);
	
	var d = match11.toString();
	var i = d.indexOf(':');
	var splits = [d.slice(0,i), d.slice(i+1)];

	var cText = splits[1].split('#');
	
	var ConsentFormText = cText[0];
	
	pageContentElement.innerHTML = '<div id="experimentSettingsWrapper" style="width:100%;"><h2>Experiment Settings</h2><div id="loader"></div><div id="expLeft"><div style="margin-left:2%;"><h3>Notification frequency</h3><span>Number of notificationquestionnaires period 1:</span><br><br><!--TODO Get value from DB--><input type="number" id="eNQam" name="eNQam" value="'+Notification_Frequency_AM+'"><br><br><span>Number of notificationquestionnaires period 2:</span><br><br><!--TODO Get value from DB--><input type="number" id="eNQpm" name="eNQpm" value="'+Notification_Frequency_PM+'"><br><br><hr><h3>Notification timeframe:</h3><span>Start time for period 1:</span><!--TODO Get value from DB--><input style="margin-left: 15px;margin-right: 15px;" type="time" id="eNSTam" name="eNSTam" value="'+Notification_Duration_AM_Start+'" min="0:00" max="11:59"><span>End time for period 1:</span><!--TODO Get value from DB--><input style="margin-left: 15px;margin-right: 15px;" type="time" id="eNETam" name="eNETam" value="'+Notification_Duration_AM_End+'" min="0:01" max="12:00"><span>Values for period 1 must be between 12 am and 12pm</span><br><br><span>Start time for period 2:</span><!--TODO Get value from DB--><input type="time" style="margin-left: 15px;margin-right: 15px;" id="eNSTpm" name="eNSTpm" value="'+Notification_Duration_PM_Start+'" min="12:00" max="23:59"><span>End time for period 2:</span><!--TODO Get value from DB--><input style="margin-left: 15px;margin-right: 15px;" type="time" id="eNETpm" name="eNETpm" value="'+Notification_Duration_PM_End+'" min="12:01" max="24:00"> <span>Values for period 2 must be between 12 pm and 12am</span><br><br><hr><h3>Miscellaneous</h3><div><span style="position: relative; top: 7px; display: inline-block;">Send the notifications for all users at the same time?</span><label style="margin-left: 25px;" class="switch"><input id="NotMode" type="checkbox" '+ Synchronize +'><span class="slider round"></span></label></div><br><span>Next experiment cycle length in days (the minimum is 1 day):</span><br><br><input type="number" id="nECL" name="nECL" value="' + Next_Experiment_Cycle + '" min="1"><br><br><button onclick="updateExperimentSettings()" style="font-size: 18pt;">Save changes</button></div></div><div id="expRight"><div style="text-align:center;"><h3>Consent form text:</h3><!--TODO Get value from DB--><textarea id="eCFT" name="eCFT" rows="25" cols="70">' + ConsentFormText + '</textarea><br><br><button onclick="updateConsentFormText()" style="font-size: 18pt;">Update Consent Form</button><span id="ConsentFormVersion" style="display: none;">' + ConsentFormVersion + '</span></div></div></div>';
}

async function loadDownloadData(){
	cleanClassNav();
	var n5 = document.getElementById("DownloadButton");
	n5.classList.add("active");
	var pageContentElement = document.getElementById("pageContent");
	pageContentElement.innerHTML = '<div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div>';
	
	var y = await getTimeframes().then(function(result) {
		return result;
	});
	
	
	var tableString = '<h3>Time frames where data has been archived already:</h3><table><tr><th>From</th><th>To</td></th></tr>';
	
	for (var key in y.data) {
		if (key != 'current_max') {
			
			var dataS = JSON.stringify(y.data[key]);
			//get rid of annoying chars
			var dataF = dataS.replace(/"/g, "").split(',');
			//add already archived timeframes to table
			tableString += '<tr><td>' + dataF[0] + '</td><td>' + dataF[1] + '</td></tr>';
		} 
	}
	
	tableString += '</table>';
	
	
    pageContentElement.innerHTML = '<div id="loader"></div><div style="text-align:center;"><h3>Select a timeframe to download data from:</h3><label for="timeframe1">From date:</label><!--Set min and max according to db--><input value="2020-01-01" type="date" id="timeframe1" name="timeframe1"><br><br><label for="timeframe2">To date:</label><input type="date" id="timeframe2" name="timeframe2"><br><br><button onclick="generateReport(false)">Download CSV</button><br><br><br><hr><br><br><button onclick="generateReport(true)">Download all available data</button><br><br>' + tableString + '</div>';
	
	//fun with dates
	Date.prototype.toDateInputValue = (function() {
    var local = new Date(this);
    local.setMinutes(this.getMinutes() - this.getTimezoneOffset());
    return local.toJSON().slice(0,10);
	});
	
	document.getElementById('timeframe2').value = new Date().toDateInputValue();
	
}

async function generateReport(check){
	
	//get user values for timeframe
	var t1 = document.getElementById("timeframe1").value;
	var t2 = document.getElementById("timeframe2").value;
	
	
	
	var data = '';
	
	if(check == false){
		
		if(t1 == "" || t2 == ""){
			alert('Please enter a valid time time frame.');
			return false;
		}
		
		var s1 = t1.split("-");
		var s2 = t2.split("-");
	
		if(s1[0] == '' || s1[1] == '' || s1[2] == '' || s2[0] == '' || s2[1] == '' || s2[2] == ''){
				alert('Please enter a valid time time frame.');
				return false;
		}
		
		//remove prefixed 0es
		c1 = s1[2].replace(/0(\d)/g, "$1");
		c2 = s1[1].replace(/0(\d)/g, "$1");
		c3 = s1[0];
			
		//remove prefixed 0es
		c4 = s2[2].replace(/0(\d)/g, "$1");
		c5 = s2[1].replace(/0(\d)/g, "$1");
		c6 = s2[0];
			
		// Check if the time frame that admin set is actually valid or not
		if(c3 == c6){
			if(c2 == c5){
				if(c1 > c4){
					alert("The start of the time frame cannot be set after the end of it");
					return;
				}else{
					data = t1 + "," + t2;
				}
			}else if(c2 > c5){
				alert("The start of the time frame cannot be set after the end of it");
				return;
			}else{
				data = t1 + "," + t2;
			}
		}else if(c3 > c6){
			alert("The start of the time frame cannot be set after the end of it");
			return;
		}else{
			data = t1 + "," + t2;
		}	
	}else{
		//standard value, could be whatever comes to mind
		data = "2020-01-01" + "," + new Date().toDateInputValue();
	}
	
	var loadDiv = document.getElementById("loader");
	
	//regular spinner
	loadDiv.innerHTML = '<div class="LoadWrapper"><div class="lds-roller"><div></div><div></div><div></div><div></div><div></div><div></div><div></div><div></div></div></div>'
	
	var x = await generateReportCall(data).then(function(result) {
		//console.log( 'Promise result: ', result);
		return result;
	});
		
	var refID = JSON.stringify(x['data']);
	refID = refID.replace(/"/g, "");
	//get reference to newly created csv
	const fileName = `reports/${refID}.csv`;
	
	//Timeout needed to wait for csv to be generated and added to firestoreage
	let promise = new Promise((res, rej) => {
        setTimeout(() => res("Now it's done!"), 5000)
    });

    // wait until the promise returns us a value
    let result = await promise; 
	
	//get firestoreage download url
	let url = await storage.ref(fileName).getDownloadURL();
	
	//Once we get the url we can remove the spinner
	loadDiv.innerHTML = '';
	
	//Sets the automatic download
	var link = document.createElement("a");
	link.download = 'report';
	link.href = url;
	document.body.appendChild(link);
	link.click();
	document.body.removeChild(link);
	delete link;
	
	location.reload();
	
}

function loadChangePw(){
	cleanClassNav();
	var n6 = document.getElementById("ChangeAdminPwButton");
	n6.classList.add("active");
	
	var pageContentElement = document.getElementById("pageContent");
    
	 pageContentElement.innerHTML = '<div id="changePwWrapper"><h2>Set a new Administrator password</h2><br><form id="changePwForm" method="post" action=""><label for="password1">Your new password:</label><input type="password" id="password1" name="password1" minlength="6"><br><br><label for="password2">Confirm password:</label><input type="password" id="password2" name="password2" minlength="6"><br><br><button type="button" onclick="changeAPW()">Change Password</button> </form></div>';
}

function logout(){
	firebase.auth().signOut().then(function() {
	  window.location.href = "https://yourmoodtracker.web.app/index.html";
	}).catch(function(error) {
	  // An error happened.
	});
}

$( "#login" ).submit(function( event ) {
 
  var nameValue = document.getElementById("name").value;
  var passValue = document.getElementById("password").value;
  
  if(nameValue == ""){
	  alert('Please enter an e-mail address');
	  //restrict what users can access the admininterface.
  }else if(nameValue != "michael.stroh.j@googlemail.com" && nameValue != "paulvahlenkamp86@gmail.com" && nameValue != "admin@test.de"){
	  alert('You need to login as an admin to continue.');
  }else{
	  firebase.auth().signInWithEmailAndPassword(nameValue, passValue).catch(function(error) {
	    
        var errorCode = error.code;
        var errorMessage = error.message;
     
        if (errorCode === 'auth/wrong-password') {
            alert('Wrong password.');
        } else {
            alert(errorMessage);
        }
	  });
  }
  
  
  return false;
});

function checkPasswordEquality(password1, password2) { 
  
    if (password1 == '') 
        alert ("Please enter Password");                      
    else if (password2 == '') 
        alert ("Please enter confirm password");                       
    else if (password1 == password2) {         
        return true; 
    } 
    else{  
        alert ("\nPassword did not match: Please try again...");
		return false;
    } 
} 

function changeAPW(){
	
	var password1 = document.getElementById("password1").value;
	var password2 = document.getElementById("password2").value;
		
	if(password1.length < 6){
		alert ("The password needs to consist of at least 6 characters!"); 
		return;
	}
	
	//set new password
	if(checkPasswordEquality(String(password1), String(password2))){
		var user = firebase.auth().currentUser;
		var newPassword = String(password1);
		user.updatePassword(newPassword).then(function() {
		  alert("Your password has been changed successfully!");
		}).catch(function(error) {
		  var r = confirm("You need to reauthenticate because you haven't renewed the login recently.\n Do you want to do that now? You will be logged out.");
		  if (r == true) {
			firebase.auth().signOut().then(function() {
			  window.location.href = "https://yourmoodtracker.web.app/index.html";
			}).catch(function(error) {
			  // An error happened.
			});
		  }
		});
	}
}