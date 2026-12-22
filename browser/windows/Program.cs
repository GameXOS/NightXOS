using Microsoft.Web.WebView2.WinForms;
using System.Drawing;
using System.Windows.Forms;
ApplicationConfiguration.Initialize();
var form=new Form{Text="NightX Browser",Width=1200,Height=800,BackColor=Color.FromArgb(20,24,49)};
var web=new WebView2{Dock=DockStyle.Fill};
var bar=new FlowLayoutPanel{Dock=DockStyle.Top,Height=48,BackColor=Color.FromArgb(35,42,78)};
var address=new TextBox{Width=650};var go=new Button{Text="Go"};var back=new Button{Text="Back"};var reload=new Button{Text="Reload"};
bar.Controls.AddRange(new Control[]{back,reload,address,go});form.Controls.Add(web);form.Controls.Add(bar);
void Open(){var s=address.Text.Trim();if(!s.Contains("://"))s="https://"+s;if(Uri.TryCreate(s,UriKind.Absolute,out var u)&&u.Scheme=="https"&&web.CoreWebView2!=null)web.Source=u;else MessageBox.Show("Enter an HTTPS address");}
go.Click+=(_,_)=>Open();back.Click+=(_,_)=>{if(web.CanGoBack)web.GoBack();};reload.Click+=(_,_)=>web.Reload();
form.Shown+=async(_,_)=>{try{await web.EnsureCoreWebView2Async();web.CoreWebView2.NavigationStarting+=(_,e)=>{if(!Uri.TryCreate(e.Uri,UriKind.Absolute,out var u)||u.Scheme!="https")e.Cancel=true;};web.CoreWebView2.NewWindowRequested+=(_,e)=>{e.Handled=true;};web.CoreWebView2.SourceChanged+=(_,_)=>address.Text=web.Source.ToString();address.Text="https://www.google.com";Open();}catch(Exception e){MessageBox.Show("WebView2 runtime required: "+e.Message);}};
Application.Run(form);
