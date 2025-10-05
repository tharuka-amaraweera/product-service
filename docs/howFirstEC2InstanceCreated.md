# How First EC2 Instance Created

1. click on launch instance
2. Give an instance name (my first instance)
   - under application and OS images selct Amazon Linux 2023 kernel 6.1 AMI.
3. select Instance type as t3.micro (free tier eligible)
4. create a new Key pair (login)
   1. i) give a key pair name(EC2 Tutorial)
   2. ii) select key pair type as RSA
   3. iii) select private key file format as .pem (for linux, mac, and windows 10 or above)
   4. iv) click on create key pair (it will download the .pem file)
6. under network seetings keep the changes as it is. 
   - i) but tick on Allow HTTP traffic from the interner.
7. keep configure storage settings as it is. (8GIB gp3)
   - i)make sure under advanced settings, delete on termination is set as yes.
8. under Advanced details,
   - i) under section user data, paste the below code snippet.

```bash
#!/bin/bash
# Use this for your user data (script from top to bottom)
# install httpd (Linux 2 version)
yum update -y
yum install -y httpd
systemctl start httpd
systemctl enable httpd
echo "<h1>Hello World from $(hostname -f)</h1>" > /var/www/html/index.html

```
9. click on launch instance